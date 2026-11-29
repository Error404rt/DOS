# 👋🧩 UNO Patches

Patches for [UNO](https://play.google.com/store/apps/details?id=com.matteljv.uno) by Mattel.

## ❓ About

Two patches for the ads of the game:

| Patch | What it does |
|---|---|
| **Dark Curtains** | While the ad is on screen, a black screen is shown instead of the ad. The countdown and the close button (X) stay visible and usable, so the ad is closed the usual way and the game still counts it as watched. |
| **Mute at sound** | The sound of the game (music and sound effects) is muted while an ad is shown. Outside of an ad the sound is not changed at all. |

Both patches only change the app on the device. Nothing is changed on the server side of the game:
the ad is still requested, still loaded and still reported to the ad network as usual.

### How to use these patches

Add this repository to Morphe Manager:

1. Open Morphe Manager and go to the patch sources.
2. Add the repository of this project, for example `https://github.com/your-account/uno-patches`.

Or use the button below, after you replaced `your-account` with your GitHub account:

<a href="https://morphe.software/add-source?github=your-account/uno-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

## 🩹 Patches list

<!-- PATCHES_START -->

<!-- Do not modify this section by hand. The patch list is generated when release.yml creates a new release.
     
     This section shows one row for each app. The details of each patch are in PATCHES.md,
     which is generated at the same time.
     
     If you wish to manually keep this list updated then remove the PATCHES_START and PATCHES_END 
     comment blocks entirely. -->

#### A list of your patches will automatically be shown here after your first patches release is created.

&nbsp;

<!-- PATCHES_END -->

## 🚀 Getting development started

To start using this template, follow these steps:

1. [Setup](https://github.com/MorpheApp/morphe-documentation/blob/main/docs/morphe-development/README.md) your development environment including adding a GitHub PAT as described [here](https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_1_setup.md#-prepare-the-environment).
2. [Create a new repository using this template](https://github.com/new?template_name=morphe-patches-template&template_owner=MorpheApp). Select create a new repository, and **enable 'Include all branches'** 
3. Enable "Allow GitHub Actions to create and approve pull requests" in your repo Settings > Actions > General > Workflow permissions
4. Update the [build.gradle.kts](patches/build.gradle.kts) file (Specifically the 
   [group of the project](patches/build.gradle.kts#L1), and the [About](patches/build.gradle.kts#L6-L11))
5. Update the [README.md](README.md) file to be specific of your repo, and update the links in the [issue templates](.github/ISSUE_TEMPLATE).
6. Choose a name for your patches project. Keep in mind you must use a name that does not 
   imply authorship by the Morphe open source project. If unsure, then simply name these 
   patches after yourself ("UserXYZ Morphe patches"). See the [NOTICE](NOTICE) for details. 
7. (Optional): Add `patches-bundle.png` to the project if you want a custom icon to show in
   Morphe Manager instead of your GitHub profile avatar.
8. (Optional): Set `INCLUDE_APP_ICONS = True` in [generate_patches_readme.py](.github/scripts/generate_patches_readme.py) to show app icons in the generated patches list.
9. (Optional): Sign your releases, so Morphe Manager refuses a release that was changed or swapped after you published it:
   1. Run `./gradlew generateSigningKey`. It creates `morphe-signing.pub` and `morphe-signing.key`.
   2. Commit `morphe-signing.pub`. Never commit `morphe-signing.key`, it is already ignored by git.
   3. Add the content of `morphe-signing.key` as the `MORPHE_SIGNING_KEY` secret in your repo
      Settings > Secrets and variables > Actions, then keep a backup of it somewhere safe and delete the file.

   Every release is signed from then on. If you lose the key or it leaks, create a new one the same way;
   users then have to confirm the new key in Morphe Manager before they get your next release.

10. Set up [AI issue triage](#-ai-issue-triage), or turn it off.

🎉 You are now ready to start creating patches!

## 🧑‍💻 Dev usage

To develop and release your Patches using this template:

- **Make all changes to the `dev` branch.**
- For local development work build your patches using the gradle task `./gradlew buildAndroid` to generate the mpp file found in `patches/build/libs/patches-*.mpp`. Apply your patches locally using Morphe Desktop tool like any other patch bundle.
- Always use [Semantic commit](https://kapeli.com/cheat_sheets/Semantic_Commits.docset/Contents/Resources/Documents/index) messages for commits. To keep it simple use only 3 commit message types: 
  - `feat: Added a new feature`
  - `fix: Some problem now fixed`
  - `chore: Random change you do not want in the user facing changelog`
- Commits of `fix:` and `feat:` will automatically generate new pre-releases and `chore:` will not create a new release.
- Users can apply your dev branch releases by enabling `pre-release` in Morphe Manager patch sources.
- When your dev branch is ready, and you want a stable release, merge dev branch to main (do not squash, and only merge).
- **Always use semantic release (release.yml)**. Do not manually upload or create releases by hand
  because many files must be updated and release.yml handles everything.

## 🧩 How the patches work

The game shows its ads with the ad SDK of Mattel (`com.mattel.ad`) and with the cross promotion
SDK (`com.mattel.crosspromotion`). The ad is displayed in a fullscreen dialog that contains the
creative of the ad, a countdown and the close button.

**Dark Curtains** hooks the creation of that dialog. The creative of the ad is hidden and the
dialog is painted black. The close button and the countdown are not touched.

Ads of a mediation network are shown in an own activity by the Google Mobile Ads SDK. That
activity is hooked as well, so the curtain is also shown for these ads. The creative is hidden
after it was loaded, because it is added to the activity after it was created.

**Mute at sound** hooks the ad callbacks of the game. The audio stream of the app is muted when the
ad is shown and restored when the ad is closed. The music and the sound effects of the game are not
affected outside of an ad.

Both patches use an extension (`extensions/extension.mpe`), which contains the code that runs on
the device.

## 🧑‍💻 Technical details

The patches use fingerprints, so they keep working when the ad code of the game changes:

| Fingerprint | Method |
|---|---|
| `DefaultImageAdFingerprint` | `com.mattel.ad.custom.DefaultImageAd.onCreate` — the default ad of the game |
| `CrossPromotionVideoFingerprint` | the video ad of the cross promotion SDK |
| `AdMobAdActivityFingerprint` | `com.google.android.gms.ads.AdActivity.onCreate` — ads of a mediation network |
| `AdShownFingerprint` | `com.mattel.ad.listener.impl.OnDefaultInterstitialAdShowListenerImpl.onAdShowedFullScreenContent` |
| `AdDismissedFingerprint` | `com.mattel.ad.listener.impl.OnDefaultInterstitialAdShowListenerImpl.onAdDismissedFullScreenContent` |
| `AdFailedToShowFingerprint` | `com.mattel.ad.listener.impl.OnDefaultInterstitialAdShowListenerImpl.onAdFailedToShowFullScreenContent` |
| `ShowInterstitialAdFingerprint` | `com.mattel.ad.MattelAdSdk.showInterstitialAd` |
| `ShowDefaultAdFingerprint` | `com.mattel.ad.MattelAdSdk.showDefaultAd` |

Every hook is optional: if a fingerprint does not match, the patch skips it and logs a message.
The patch only fails when none of its hooks matched.

## 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License

UNO Patches are licensed under the [GNU General Public License v3.0](LICENSE)
