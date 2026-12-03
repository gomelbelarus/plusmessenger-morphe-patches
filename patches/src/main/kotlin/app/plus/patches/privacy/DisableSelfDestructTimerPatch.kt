package app.plus.patches.privacy

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS

@Suppress("unused")
val disableSelfDestructTimerPatch = patch(
    name = "Disable self-destruct timer",
    description = "Исчезающие (одноразовые / с таймером) фото и видео открываются как обычные медиа: " +
            "без размытия, без SecretMediaViewer и без запуска таймера самоуничтожения.",
    default = true
) {
    compatibleWith(COMPATIBILITY_PLUS)

    execute {
        // MessageObject.isSecretMedia() -> false
        IsSecretMediaFingerprint.method.returnEarly(false)
        // MessageObject.needDrawBluredPreview() -> false
        NeedDrawBluredPreviewFingerprint.method.returnEarly(false)
    }
}
