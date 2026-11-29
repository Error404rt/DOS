package app.unopatches.patches.uno

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.unopatches.patches.shared.Constants.COMPATIBILITY_UNO

/**
 * Mute at sound.
 *
 * Mutes the sound of the game while an ad is on screen and restores it afterwards.
 *
 * The music and the sounds of the game are not affected outside of an ad, they are only muted
 * while the ad is shown.
 */
@Suppress("unused")
val muteAdSoundPatch = patch(
    name = "Mute at sound",
    description = "Mutes the sound of the game while an ad is shown.",
    default = true
) {
    compatibleWith(COMPATIBILITY_UNO)

    category("Ads")

    extendWith("extensions/extension.mpe")

    execute {
        var hooked = 0

        // The default ad of the game is shown in a dialog.
        // The dialog does not report a close event, so the audio is restored by a watcher.
        hooked += hook("DefaultImageAd.onCreate", DefaultImageAdFingerprint) { method ->
            method.addInstructions(
                method.implementation!!.instructions.size - 1,
                """
                    invoke-static {p0}, Lapp/unopatches/extension/extension/UnoAdExtension;->muteAudioAndWatchDialog(Landroid/app/Dialog;)V
                """.trimIndent()
            )
        }

        // Remember the activity, so the audio can be muted when an ad of a mediation network is shown.
        hooked += hook("MattelAdSdk.showInterstitialAd", ShowInterstitialAdFingerprint) { method ->
            method.addInstruction(
                0,
                "invoke-static {p1}, Lapp/unopatches/extension/extension/UnoAdExtension;->setContext(Landroid/content/Context;)V"
            )
        }

        hooked += hook("MattelAdSdk.showDefaultAd", ShowDefaultAdFingerprint) { method ->
            method.addInstruction(
                0,
                "invoke-static {p1}, Lapp/unopatches/extension/extension/UnoAdExtension;->setContext(Landroid/content/Context;)V"
            )
        }

        // The ad is on screen.
        hooked += hook("onAdShowedFullScreenContent", AdShownFingerprint) { method ->
            method.addInstruction(
                0,
                "invoke-static {}, Lapp/unopatches/extension/extension/UnoAdExtension;->muteAudio(Landroid/content/Context;)V"
            )
        }

        // The ad is closed.
        hooked += hook("onAdDismissedFullScreenContent", AdDismissedFingerprint) { method ->
            method.addInstruction(
                0,
                "invoke-static {}, Lapp/unopatches/extension/extension/UnoAdExtension;->unmuteAudio()V"
            )
        }

        // The ad could not be shown, for example because there was no ad to fill the request.
        hooked += hook("onAdFailedToShowFullScreenContent", AdFailedToShowFingerprint) { method ->
            method.addInstruction(
                0,
                "invoke-static {}, Lapp/unopatches/extension/extension/UnoAdExtension;->unmuteAudio()V"
            )
        }

        if (hooked == 0) {
            throw PatchException("Could not find the ad callbacks of the game.")
        }
    }
}
