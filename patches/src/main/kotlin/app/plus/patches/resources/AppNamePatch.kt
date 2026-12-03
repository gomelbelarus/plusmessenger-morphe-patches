// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.resources

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS

private const val APP_NAME = "Telegram"

@Suppress("unused")
val appNamePatch = patch(
    name = "App name Telegram",
    description = "Меняет имя приложения с «Plus» / «Plus Messenger» на «Telegram». Автор: Айфона нет (4PDA).",
    default = true
) {
    compatibleWith(COMPATIBILITY_PLUS)

    execute {
        // Значения, записанные так, заменяют одноимённые строки APK и ничего не удаляют.
        // ShortAppName — подпись под иконкой (android:label приложения),
        // AppName — имя в самом приложении и у LaunchActivity.
        resourceFile("res/values/strings.xml", copy = false).apply {
            parentFile?.mkdirs()
            writeText(
                """
                <?xml version="1.0" encoding="utf-8"?>
                <resources>
                    <string name="AppName">$APP_NAME</string>
                    <string name="ShortAppName">$APP_NAME</string>
                </resources>
                """.trimIndent()
            )
        }
    }
}
