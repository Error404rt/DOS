## [1.1.0](https://github.com/Error404rt/DOS/compare/v1.0.1...v1.1.0) (2026-12-08)

### ✨ New Features

* Added the Fast Skip patch and the detection of the ad network activities ([186fe9b](https://github.com/Error404rt/DOS/commit/186fe9bf9f4b2e8e4822af1eed202dbc09a8ea02))

## Unreleased

### ✨ New Features

* Added the **Fast Skip** patch: an ad is only shown for 5 seconds, then it is closed with its own close button, so the ad counts as watched and a rewarded ad still gives its reward

### 🔧 Improvements

* Detect the activities of the ad networks by their class, so an ad is covered even when the game shows it without asking the ad SDK first
* Cover the dialog of the cross promotion SDK (video, web and image ads) with the curtain
* Cover the ads of every ad network that is bundled with the game: AdMob, AppLovin, InMobi, IronSource and BidMachine, Mbridge, Moloco, Liftoff and Vungle, Unity Ads and Facebook Audience Network
* Hide the creative of an ad by its size, so the close button of an ad stays visible in portrait and in landscape
* Keep the curtain of an ad while it is in the background, it is only removed when the ad is gone

## [1.0.1](https://github.com/Error404rt/DOS/compare/v1.0.0...v1.0.1) (2026-12-02)

### 🐛 Bug Fixes

* Cover the ads of every mediation network with the curtain and the mute ([40ae7db](https://github.com/Error404rt/DOS/commit/40ae7db50ef1609fe52c92b665c47980e17e9453))

## 1.0.0 (2026-11-30)

### ✨ New Features

* Added the dark curtain for ads of a mediation network ([3da6ab6](https://github.com/Error404rt/DOS/commit/3da6ab6df486c5ae263c540733694317a8bc9d0b))
* Added UNO patches for Dark Curtains and Mute at sound ([4a9e102](https://github.com/Error404rt/DOS/commit/4a9e10273b88a16b710d26e299d96587dd464ad5))

### 🐛 Bug Fixes

* Declare an app target for the compatibility, the patch list could not be generated ([5701bdf](https://github.com/Error404rt/DOS/commit/5701bdface33ddecbaf2b16b2d6f4518c7ed6e33))
