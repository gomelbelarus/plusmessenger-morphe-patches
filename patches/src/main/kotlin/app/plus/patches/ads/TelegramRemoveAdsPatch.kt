// Plus Messenger Morphe patches — автор: Айфона нет
// 4PDA: https://4pda.to/forum/index.php?showuser=1696789 · Telegram: https://t.me/DroidModded

package app.plus.patches.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.plus.patches.shared.Constants.COMPATIBILITY_PLUS
import app.plus.patches.shared.GetFeedSponsoredMessagesFingerprint
import app.plus.patches.shared.GetPromoDataFingerprint
import app.plus.patches.shared.GetSponsoredMessagesFingerprint
import app.plus.patches.shared.IsSponsoredDisabledFingerprint
import app.plus.patches.shared.VideoAdsLoadFingerprint

/**
 * Remove ads.
 *
 * Отключает все источники рекламы в Plus Messenger:
 * - isSponsoredDisabled (Lco8.c3) → true (реклама отключена);
 * - getSponsoredMessages (Lco8.f2) → null (нет запроса спонсорских сообщений);
 * - getPromoData (Lco8.W) → return-void (нет промо-загрузки);
 * - feed/search ads (Lsz8.e1) → return-void;
 * - VideoAds.load → return-void (нет видео-рекламы).
 * Автор: Айфона нет (4PDA).
 */
@Suppress("unused")
val telegramRemoveAdsPatch = bytecodePatch(
    name = "Remove ads",
    description = "Отключает все источники рекламы: sponsored-сообщения, промо-загрузку, " +
            "рекламу в ленте/поиске и видео-рекламу.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PLUS)

    execute {
        // isSponsoredDisabled → true (ads off).
        IsSponsoredDisabledFingerprint.methodOrNull?.apply {
            addInstructions(0, """
                const/4 v0, 0x1
                return v0
            """)
        }

        // getSponsoredMessages → null.
        GetSponsoredMessagesFingerprint.methodOrNull?.apply {
            addInstructions(0, """
                const/4 v0, 0x0
                return-object v0
            """)
        }

        // getPromoData → return-void.
        GetPromoDataFingerprint.methodOrNull?.apply {
            addInstructions(0, "return-void")
        }

        // feed/search ads → return-void.
        GetFeedSponsoredMessagesFingerprint.methodOrNull?.apply {
            addInstructions(0, "return-void")
        }

        // VideoAds.load → return-void.
        VideoAdsLoadFingerprint.methodOrNull?.apply {
            addInstructions(0, "return-void")
        }
    }
}
