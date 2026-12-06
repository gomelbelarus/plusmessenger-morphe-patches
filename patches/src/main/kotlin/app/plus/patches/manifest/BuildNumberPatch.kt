// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.manifest

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS

private const val FORCED_VERSION_CODE = "99999"

/**
 * Нумерация сборки (versionCode) — атрибут корневого элемента <manifest>:
 * <manifest android:versionCode="22791" ...>
 *
 * Патч использует binary-aware API [resourceXml], который редактирует
 * compiled AndroidManifest.xml напрямую в бинарной форме и корректно
 * кодирует значение как типизированный integer (isTypedValue), поэтому
 * android:versionCode принимает значение 99999.
 */
@Suppress("unused")
val buildNumberPatch = patch(
    name = "Build number 99999",
    description = "Всегда задаёт номер сборки (versionCode) равный 99999 в AndroidManifest.xml, " +
            "независимо от исходного versionCode приложения.",
    default = true
) {
    compatibleWith(COMPATIBILITY_PLUS)

    execute {
        resourceXml("AndroidManifest.xml").use { xml ->
            xml.root.setAttribute("android:versionCode", FORCED_VERSION_CODE)
        }
    }
}
