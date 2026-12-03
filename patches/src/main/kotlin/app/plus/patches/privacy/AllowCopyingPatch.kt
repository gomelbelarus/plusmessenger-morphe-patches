// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.privacy

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS
import app.plus.patches.shared.forEachMethodWithInstruction
import app.plus.patches.shared.matchingIndicesDescending
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private val NO_FORWARDS_FIELDS = setOf("noforwards", "noforwards_my_enabled", "noforwards_peer_enabled")

/**
 * Чтение флагов запрета копирования/пересылки:
 * Message.noforwards, Chat.noforwards, UserFull.noforwards_my_enabled / noforwards_peer_enabled.
 */
private fun Instruction.isNoForwardsRead(): Boolean {
    if (opcode != Opcode.IGET_BOOLEAN) return false
    val ref = (this as ReferenceInstruction).reference as? FieldReference ?: return false
    return ref.name in NO_FORWARDS_FIELDS && ref.definingClass.startsWith("Lorg/telegram/tgnet/")
}

private const val ENCRYPTED_CHAT = "Lorg/telegram/tgnet/TLRPC\$EncryptedChat;"

@Suppress("unused")
val allowCopyingPatch = patch(
    name = "Allow copying",
    description = "Разрешает копирование, сохранение и пересылку в защищённых чатах/каналах " +
            "и в личных и секретных чатах (игнорирует noforwards и запрет копирования). Автор: Айфона нет (4PDA).",
    default = true
) {
    compatibleWith(COMPATIBILITY_PLUS)

    execute {
        // 1. Все проверки noforwards вне TL-сериализации -> false.
        //    Сюда же попадают MessagesController.isChatNoForwards(Chat) (co8.F2)
        //    и проверка UserFull (co8.j3), на которых держится ChatActivity.K8().
        val count = forEachMethodWithInstruction(
            classFilter = { !it.type.startsWith("Lorg/telegram/tgnet/") && !it.type.startsWith("Lapp/plus/") },
            predicate = { it.isNoForwardsRead() }
        ) { method ->
            method.matchingIndicesDescending { it.isNoForwardsRead() }.forEach { index ->
                val register = (method.implementation!!.instructions[index] as TwoRegisterInstruction).registerA
                method.replaceInstruction(index, "const/4 v$register, 0x0")
            }
        }
        if (count == 0) throw PatchException("Не найдено проверок noforwards")

        // 2. Контекстное меню сообщения в секретном чате: меню строится так,
        //    будто это обычный личный чат (появляются «Копировать», «Переслать», «Сохранить»).
        CreateMessageMenuFingerprint.method.apply {
            val chatActivity = definingClass
            matchingIndicesDescending { instruction ->
                if (instruction.opcode != Opcode.IGET_OBJECT) return@matchingIndicesDescending false
                val ref = (instruction as ReferenceInstruction).reference as FieldReference
                ref.definingClass == chatActivity && ref.type == ENCRYPTED_CHAT
            }.forEach { index ->
                val register = (implementation!!.instructions[index] as TwoRegisterInstruction).registerA
                replaceInstruction(index, "const/4 v$register, 0x0")
            }
        }
    }
}
