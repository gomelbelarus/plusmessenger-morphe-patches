// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.content

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.PatchException
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS
import app.plus.patches.shared.ConnectionsManagerCertHashFingerprint
import app.plus.patches.shared.SafetyNetCheckFingerprint
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// SHA-256 хэш оригинального сертификата подписи Plus Messenger (DER X.509).
// Это значение, которое Telegram-протокол ожидает при входе в аккаунт.
private const val PLUS_CERT_SHA256 =
    "6EBB622268AAD319DBE8A1F414837D2843A9B35856AEFB7DEE2971A3D493F276"

/**
 * Bypass integrity check.
 *
 * Имитирует результаты проверки целостности, чтобы логин в аккаунт работал
 * на патченой APK:
 * - в ConnectionsManager.<init> SHA-256 хэш сертификата (вычисляется через
 *   Utilities.g([B)String) заменяется на хэш оригинального Plus-сертификата;
 * - в Lfo7.u1 (SafetyNet) JSONObject.optBoolean("basicIntegrity") и
 *   optBoolean("ctsProfileMatch") принудительно возвращают true.
 * Автор: Айфона нет (4PDA).
 */
@Suppress("unused")
val telegramBypassIntegrityCheckPatch = bytecodePatch(
    name = "Bypass integrity check",
    description = "Преодолевает проверку целостности: заменяет SHA-256 хэш сертификата в " +
            "ConnectionsManager на оригинальный Plus и заставляет SafetyNet-проверки " +
            "basicIntegrity/ctsProfileMatch возвращать true.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PLUS)

    execute {
        // Certificate fingerprint.
        ConnectionsManagerCertHashFingerprint.methodOrNull?.apply {
            val instructions = implementation!!.instructions.toList()
            val callIndices = instructions.indices.filter { index ->
                val reference = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
                reference?.definingClass == "Lorg/telegram/messenger/Utilities;" &&
                    reference.name == "g" && reference.parameterTypes == listOf("[B") &&
                    reference.returnType == "Ljava/lang/String;"
            }
            require(callIndices.isNotEmpty()) {
                "В ConnectionsManager.<init> не найден вызов Utilities.g([B)String"
            }
            callIndices.sortedDescending().forEach { index ->
                require(instructions.getOrNull(index + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT) {
                    "Вызов Utilities.g не сопровождается move-result-object"
                }
                val register = (instructions[index + 1] as OneRegisterInstruction).registerA
                replaceInstruction(index, "const-string v$register, \"$PLUS_CERT_SHA256\"")
                replaceInstruction(index + 1, "nop")
            }
        } ?: throw PatchException("ConnectionsManager.<init> (хэш сертификата) не найден")

        // SafetyNet JSONObject.optBoolean("basicIntegrity") / optBoolean("ctsProfileMatch").
        SafetyNetCheckFingerprint.methodOrNull?.apply {
            val instructions = implementation!!.instructions.toList()
            val resultIndices = instructions.mapIndexedNotNull { index, instruction ->
                if (instruction.opcode != Opcode.CONST_STRING) return@mapIndexedNotNull null
                val string = (instruction as? ReferenceInstruction)?.reference as? StringReference
                if (string?.string != "basicIntegrity" && string?.string != "ctsProfileMatch") {
                    return@mapIndexedNotNull null
                }
                val invoke = instructions.getOrNull(index + 1)
                val methodRef = (invoke as? ReferenceInstruction)?.reference as? MethodReference
                val result = instructions.getOrNull(index + 2)
                if (invoke?.opcode == Opcode.INVOKE_VIRTUAL &&
                    methodRef != null &&
                    methodRef.definingClass == "Lorg/json/JSONObject;" &&
                    methodRef.name == "optBoolean" &&
                    result?.opcode == Opcode.MOVE_RESULT
                ) index + 2 else null
            }.distinct().sortedDescending()

            require(resultIndices.size == 2) {
                "Ожидались два результата optBoolean integrity, найдено ${resultIndices.size}"
            }
            resultIndices.forEach { patchIndex ->
                val register = getInstruction<OneRegisterInstruction>(patchIndex).registerA
                replaceInstruction(patchIndex, "const/4 v$register, 0x1")
            }
        } ?: throw PatchException("Lfo7.u1 (SafetyNet) не найден")
    }
}
