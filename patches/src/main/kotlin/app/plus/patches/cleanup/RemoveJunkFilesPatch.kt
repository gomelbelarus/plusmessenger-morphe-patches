// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.cleanup

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

private const val COMMONMARK_ENTITIES = "/org/commonmark/internal/util/entities.properties"

/** Папки в корне APK, которые удаляются целиком. */
private val JUNK_DIRECTORIES = listOf(
    "kotlin/",
    "com/",
    "fabric/",
    "META-INF/",
    "okhttp3/",
    "org/",
    "assets/dexopt/",
)

/**
 * Файлы в корне APK: *.properties, *.proto, *.txt, *.lst, *.level, *.bin
 * (play-services-*.properties, firebase-*.properties, builddef.lst, version.txt,
 * DebugProbesKt.bin, client_analytics.proto, car-app-api.level и т.д.).
 */
private val JUNK_ROOT_FILE = Regex("""[^/]+\.(properties|proto|txt|lst|level|bin)""")

/** commonmark Html5Entities.<clinit> (nh6) — читает entities.properties из org/. */
internal object CommonmarkEntitiesFingerprint : Fingerprint(
    name = "<clinit>",
    returnType = "V",
    strings = listOf(COMMONMARK_ENTITIES),
)

@Suppress("unused")
val removeJunkFilesPatch = patch(
    name = "Удаление мусорных файлов",
    description = "Удаляет папки kotlin, com, fabric, META-INF, okhttp3, org, assets/dexopt " +
            "и служебные файлы в корне APK (*.properties, *.proto, version.txt, builddef.lst, " +
            "DebugProbesKt.bin и т.д.). Автор: Айфона нет (4PDA).",
    default = true
) {
    compatibleWith(COMPATIBILITY_PLUS)

    execute {
        // Без org/commonmark/.../entities.properties статический инициализатор commonmark
        // упал бы с NullPointerException (InputStreamReader(null)), а приложение — при разборе
        // Markdown. Если файла нет, подставляем пустой поток: таблица HTML-сущностей просто пустая.
        CommonmarkEntitiesFingerprint.methodOrNull?.apply {
            val instructions = implementation!!.instructions
            val callIndex = instructions.indexOfFirst { instruction ->
                instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((instruction as ReferenceInstruction).reference as MethodReference).name == "getResourceAsStream"
            }
            if (callIndex < 0) throw PatchException("getResourceAsStream не найден в commonmark")
            val moveResultIndex = callIndex + 1
            val stream = (getInstruction(moveResultIndex) as OneRegisterInstruction).registerA
            val continueIndex = moveResultIndex + 1
            // Следующая инструкция — const-string vX, "UTF-8": её регистр всё равно
            // перезаписывается, поэтому его можно взять как временный.
            val next = getInstruction(continueIndex)
            if (next.opcode != Opcode.CONST_STRING) throw PatchException("Неожиданный код в commonmark")
            val temp = (next as OneRegisterInstruction).registerA

            addInstructionsWithLabels(
                continueIndex,
                """
                    if-nez v$stream, :stream_ok
                    new-instance v$stream, Ljava/io/ByteArrayInputStream;
                    const/4 v$temp, 0x0
                    new-array v$temp, v$temp, [B
                    invoke-direct {v$stream, v$temp}, Ljava/io/ByteArrayInputStream;-><init>([B)V
                """,
                ExternalLabel("stream_ok", next),
            )
        }

        var deleted = 0
        val entries = listApkEntries()

        JUNK_DIRECTORIES.forEach { directory ->
            if (entries.any { it.startsWith(directory) }) {
                deleteResource(directory)
                deleted += entries.count { it.startsWith(directory) }
            }
        }

        entries.filter { JUNK_ROOT_FILE.matches(it) }.forEach { file ->
            deleteResource(file)
            deleted++
        }

        Logger.getLogger("RemoveJunkFiles").info("Удалено мусорных файлов: $deleted")
    }
}
