package app.plus.patches.shared

import app.morphe.patcher.patch.patch

/**
 * Внутренний патч: добавляет в приложение dex со вспомогательными классами
 * AntiDeleteHelper (дословно из AntiDelete_PlusMessenger.txt) и SecureHelper.
 * Исходники smali лежат в patches/src/main/smali.
 */
val helpersPatch = patch {
    extendWith("extensions/plus-helpers.dex")
}
