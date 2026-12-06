// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.manifest

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS
import org.w3c.dom.Element

private const val FORCED_VERSION_CODE = "99999"

@Suppress("unused")
val buildNumberPatch = patch(
    name = "Build number 99999",
    description = "Всегда задаёт номер сборки (versionCode) равный 99999 в AndroidManifest.xml, " +\
            "независимо от исходного versionCode приложения.",
    default = true
) {
    compatibleWith(COMPATIBILITY_PLUS)

    execute {
        document("AndroidManifest.xml").use { document ->
            // versionCode — атрибут корневого элемента <manifest>:
            // <manifest android:versionCode="22791" ...>
            val manifest: Element = document.documentElement
            manifest.setAttribute("android:versionCode", FORCED_VERSION_CODE)
        }
    }
}
