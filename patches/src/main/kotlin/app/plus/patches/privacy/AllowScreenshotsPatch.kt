// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.privacy

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS
import app.plus.patches.shared.Constants.SECURE_HELPER
import app.plus.patches.shared.forEachMethodWithInstruction
import app.plus.patches.shared.helpersPatch
import app.plus.patches.shared.matchingIndicesDescending
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val WINDOW = "Landroid/view/Window;"
private const val SURFACE_VIEW = "Landroid/view/SurfaceView;"
private const val LAYOUT_PARAMS = "Landroid/view/WindowManager\$LayoutParams;"

private val INVOKE_VIRTUAL = setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE)

private fun Instruction.methodRef(): MethodReference? =
    if (opcode in INVOKE_VIRTUAL) (this as ReferenceInstruction).reference as? MethodReference else null

/** window.addFlags(...) / window.setFlags(...) / surfaceView.setSecure(...) */
private fun Instruction.replacementTarget(): String? {
    val ref = methodRef() ?: return null
    return when {
        ref.definingClass == WINDOW && ref.name == "addFlags" -> "addFlags(${WINDOW}I)V"
        ref.definingClass == WINDOW && ref.name == "setFlags" -> "setFlags(${WINDOW}II)V"
        ref.definingClass == SURFACE_VIEW && ref.name == "setSecure" -> "setSecure(${SURFACE_VIEW}Z)V"
        else -> null
    }
}

/** layoutParams.flags = ... (WindowManager.LayoutParams, например в PhotoViewer). */
private fun Instruction.isLayoutParamsFlagsWrite(): Boolean {
    if (opcode != Opcode.IPUT) return false
    val ref = (this as ReferenceInstruction).reference as? FieldReference ?: return false
    return ref.definingClass == LAYOUT_PARAMS && ref.name == "flags"
}

@Suppress("unused")
val allowScreenshotsPatch = patch(
    name = "Allow screenshots",
    description = "Разрешает скриншоты и запись экрана везде: снимает FLAG_SECURE со всех окон " +
            "(секретные чаты, исчезающие медиа, защищённые каналы, пароль и т.д.). Автор: Айфона нет (4PDA).",
    default = true
) {
    compatibleWith(COMPATIBILITY_PLUS)
    dependsOn(helpersPatch)

    execute {
        // 1. Window.addFlags / Window.setFlags / SurfaceView.setSecure
        //    -> статические обёртки SecureHelper, которые вырезают 0x2000.
        val calls = forEachMethodWithInstruction(predicate = { it.replacementTarget() != null }) { method ->
            method.matchingIndicesDescending { it.replacementTarget() != null }.forEach { index ->
                val instruction = method.implementation!!.instructions[index]
                val target = "$SECURE_HELPER->${instruction.replacementTarget()}"
                val smali = if (instruction is RegisterRangeInstruction) {
                    val first = instruction.startRegister
                    val last = first + instruction.registerCount - 1
                    "invoke-static/range {v$first .. v$last}, $target"
                } else {
                    val i = instruction as Instruction35c
                    val registers = listOf(i.registerC, i.registerD, i.registerE, i.registerF, i.registerG)
                        .take(i.registerCount)
                        .joinToString { "v$it" }
                    "invoke-static {$registers}, $target"
                }
                method.replaceInstruction(index, smali)
            }
        }

        // 2. layoutParams.flags = x  ->  layoutParams.flags = SecureHelper.strip(x)
        val writes = forEachMethodWithInstruction(predicate = { it.isLayoutParamsFlagsWrite() }) { method ->
            method.matchingIndicesDescending { it.isLayoutParamsFlagsWrite() }.forEach { index ->
                val register = (method.implementation!!.instructions[index] as TwoRegisterInstruction).registerA
                method.addInstructionsAtControlFlowLabel(
                    index,
                    """
                        invoke-static/range {v$register .. v$register}, $SECURE_HELPER->strip(I)I
                        move-result v$register
                    """
                )
            }
        }

        if (calls + writes == 0) throw PatchException("Не найдено ни одного места установки FLAG_SECURE")
    }
}
