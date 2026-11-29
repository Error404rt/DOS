package app.unopatches.patches.uno

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.unopatches.patches.shared.Constants.COMPATIBILITY_UNO

/**
 * Dark Curtains.
 *
 * The ad of the game is shown in a fullscreen dialog. This patch hides the creative of the ad and
 * paints the dialog black, so nothing of the ad is visible anymore.
 *
 * The countdown and the close button are not touched, so the ad is closed the usual way and the
 * game still counts the ad as watched.
 *
 * The patch does not change anything on the server side of the game.
 */
@Suppress("unused")
val darkCurtainsPatch = patch(
    name = "Dark Curtains",
    description = "Shows a black screen instead of the ad. The countdown and the close button stay usable.",
    default = true
) {
    compatibleWith(COMPATIBILITY_UNO)

    category("Ads")

    extendWith("extensions/extension.mpe")

    execute {
        var hooked = 0

        // The default ad of the game, an image ad with a countdown and a close button.
        hooked += hook("DefaultImageAd.onCreate", DefaultImageAdFingerprint) { method ->
            method.addInstructions(
                method.implementation!!.instructions.size - 1,
                """
                    iget-object v0, p0, Lcom/mattel/ad/custom/DefaultImageAd;->closeContainerView:Landroid/view/View;
                    iget-object v1, p0, Lcom/mattel/ad/custom/DefaultImageAd;->countDownView:Lcom/mattel/ad/custom/CountDownProgressBar;
                    invoke-static {p0, v0, v1}, Lapp/unopatches/extension/extension/UnoAdExtension;->applyDarkCurtain(Landroid/app/Dialog;Landroid/view/View;Landroid/view/View;)V
                """.trimIndent()
            )
        }

        // The video ad of the cross promotion SDK.
        hooked += hook("CrossPromotion video", CrossPromotionVideoFingerprint) { method ->
            method.addInstruction(
                0,
                "invoke-static {p0}, Lapp/unopatches/extension/extension/UnoAdExtension;->applyDarkCurtain(Landroid/app/Dialog;)V"
            )
        }

        // Ads of a mediation network are shown in an own activity.
        hooked += hook("AdMob AdActivity", AdMobAdActivityFingerprint) { method ->
            method.addInstruction(
                0,
                "invoke-static {p0}, Lapp/unopatches/extension/extension/UnoAdExtension;->applyDarkCurtain(Landroid/app/Activity;)V"
            )
        }

        if (hooked == 0) {
            throw PatchException("Could not find the ad dialog of the game.")
        }
    }
}
