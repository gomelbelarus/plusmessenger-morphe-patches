// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.localization

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * mgk.a(Locale)Ljava/lang/String; (classes2.dex) — по локали возвращает имя файла
 * локализации: «localization_ru.bin», «localization_uk.bin» и т.д. Имя затем передается
 * в ai7.c(Context, filename, ...), который открывает assets/<filename> и загружает строки.
 *
 * Единственный вызовщик — LocaleController (uh7), в двух точках, обе для имени файла локали.
 */
internal object LocalizationFileFingerprint : Fingerprint(
    definingClass = "Lmgk;",
    name = "a",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/util/Locale;"),
    strings = listOf("localization_ru.bin", "localization_uk.bin"),
)

/**
 * Принудительный русский язык.
 *
 * Заставляет приложение всегда использовать «localization_ru.bin», даже если в настройках
 * выбран любой другой язык (например, украинский): метод [LocalizationFileFingerprint]
 * всегда возвращает «localization_ru.bin», поэтому загружаются русские строки локализации.
 * Автор: Айфона нет (4PDA).
 */
@Suppress("unused")
val forceRussianPatch = patch(
    name = "Force Russian language",
    description = "Принудительно использует русский язык: всегда загружает localization_ru.bin, даже если в настройках выбран украинский (или другой) язык. Автор: Айфона нет (4PDA).",
    default = true
) {
    compatibleWith(COMPATIBILITY_PLUS)

    execute {
        // Метод сразу возвращает «localization_ru.bin» независимо от переданной локали.
        LocalizationFileFingerprint.method.returnEarly("localization_ru.bin")
    }
}
