// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS
import app.plus.patches.shared.AntiTtlReportFingerprint
import app.plus.patches.shared.AntiTtlStoryOpenFingerprint
import app.plus.patches.shared.AntiTtlStoryScrollFingerprint
import app.plus.patches.shared.ChannelBotAdPostsFingerprint
import app.plus.patches.shared.ProxySponsorsFingerprint
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Remove ads (новый способ для 13.5.0.0).
 *
 * Пять частей, адаптированных из инструкции MT Manager «удаление рекламы»:
 * 1. Прокси-спонсоры (закреплённый канал прокси): метод X(Z)V (xp8) переписывается
 *    в return-void — прокси-спонсоры никогда не загружаются.
 * 2. Рекламные посты в каналах/ботах: в обработчике run (ol8), где читается
 *    Lp5f;->messages и проверяется isEmpty, после move-result вставляется
 *    const/16 0x1 — список всегда «не пуст», рекламные посты игнорируются.
 * 3. Отчёт об удалении TTL-медиа: в методе a4(JIJ)V (xp8), после posting zc4.b
 *    убирается условие отправки отчёта — вставляется return-void.
 * 4. Приватные Stories — открытие истории: метод Y (m3d) → const/4 v0, 0x0; return v0.
 * 5. Приватные Stories — пролистывание/закрытие: метод W(J)V (m3d) → return-void.
 *
 * Якоря перепроверены непосредственно в stock-смали Plus Messenger 13.5.0.0
 * (build 22908): xp8.X @44898, ol8.run isEmpty @1702, xp8.a4 @48599,
 * m3d.Y @2476, m3d.W @2283.
 *
 * Автор: Айфона нет (4PDA).
 */
@Suppress("unused")
val telegramRemoveAdsPatch = bytecodePatch(
    name = "09 Remove ads",
    description = "Удаляет рекламу и блокирует anti-TTL (новый способ для 13.5.0.0): прокси-спонсоры (xp8.X) переписываются в return-void, рекламные посты в каналах/ботах всегда игнорируются (isEmpty → const 0x1), отчёт об удалении TTL-медиа не отправляется (xp8.a4), приватные Stories не открываются/пролистываются (m3d.Y/W).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PLUS)

    execute {
        // ─── 1. Прокси-спонсоры: xp8.X(Z)V → return-void ─────────────────
        ProxySponsorsFingerprint.methodOrNull?.apply {
            addInstructions(0, "return-void")
        }

        // ─── 2. Рекламные посты в каналах/ботах: ol8.run isEmpty → const 0x1 ─
        // В run(TLObject, TL_error) ol8: iget-object Lp5f->messages → invoke
        // isEmpty → move-result. После move-result вставляем const/16 0x1:
        // список всегда «не пуст», рекламные посты игнорируются.
        runCatching {
            val postMethod = ChannelBotAdPostsFingerprint.methodOrNull
                ?: return@runCatching
            val instructions = postMethod.implementation?.instructions?.toList()
                ?: return@runCatching

            // Индекс iget-object ... Lp5f;->messages.
            val igetIndex = instructions.indexOfFirst { instruction ->
                instruction.opcode == Opcode.IGET_OBJECT &&
                    instruction.toString().contains(
                        "Lp5f;->messages:Ljava/util/ArrayList;"
                    )
            }
            if (igetIndex < 0) return@runCatching

            // Следующие: invoke isEmpty → move-result.
            if (igetIndex + 2 >= instructions.size) return@runCatching
            val invokeInstruction = instructions[igetIndex + 1]
            val moveInstruction = instructions[igetIndex + 2]
            if (invokeInstruction.opcode != Opcode.INVOKE_VIRTUAL ||
                moveInstruction.opcode != Opcode.MOVE_RESULT
            ) {
                return@runCatching
            }

            // Регистр цели move-result (результат isEmpty).
            val register = (moveInstruction as OneRegisterInstruction).registerA

            // Вставляем const/16 0x1 ПОСЛЕ move-result (как в модификации):
            // результат isEmpty сразу переопределяется на 1.
            postMethod.addInstructions(igetIndex + 3, "const/16 v$register, 0x1")
        }

        // ─── 3. Отчёт об удалении TTL-медиа: xp8.a4(JIJ)V ─────────────────
        // Сохраняем posting zc4.b, после него вставляем return-void — условие
        // отправки отчёта (fjf/Litf) становится невыполнимым.
        runCatching {
            val ttlMethod = AntiTtlReportFingerprint.methodOrNull
                ?: return@runCatching
            val instructions = ttlMethod.implementation?.instructions?.toList()
                ?: return@runCatching

            // Индекс invoke-virtual {...}, Lzc4;->b(Ljava/lang/Runnable;)V.
            val zc4Index = instructions.indexOfFirst { instruction ->
                instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                    (instruction as? ReferenceInstruction)?.reference is MethodReference &&
                    (instruction.reference as MethodReference).let {
                        it.definingClass == "Lzc4;" && it.name == "b"
                    }
            }
            if (zc4Index < 0) return@runCatching

            ttlMethod.addInstructions(zc4Index + 1, "return-void")
        }

        // ─── 4. Приватные Stories — открытие истории: m3d.Y → return 0 ────
        runCatching {
            AntiTtlStoryOpenFingerprint.methodOrNull?.apply {
                addInstructions(0, "const/4 v0, 0x0\nreturn v0")
            }
        }

        // ─── 5. Приватные Stories — пролистывание/закрытие: m3d.W → return-void
        runCatching {
            AntiTtlStoryScrollFingerprint.methodOrNull?.apply {
                addInstructions(0, "return-void")
            }
        }
    }
}
