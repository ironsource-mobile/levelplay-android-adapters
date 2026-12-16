# Changelog

## Version 5.21.0
* Fixed adaptive banners on In-App Bidding rendering at the default 320x50 size instead of the requested adaptive size
* The requested banner size is now sent with In-App Bidding requests for all banner sizes
* **Important**: adaptive banners loaded through In-App Bidding are now taller (large anchored adaptive size, as non-bidding adaptive banners have been since 5.10.0). Make sure your banner layout supports the new height before updating

## Version 5.20.0
* Supporting SDK version 1.7.0

## Version 5.19.0
* Supporting SDK version 1.6.0

## Version 5.18.0
* Network SDKs are now declared as dependencies of their respective adapters, eliminating the need to add them separately to the app's Gradle file

## Version 5.17.0
* Adopted `setAgeRestrictedTreatment()` in place of the deprecated `setTagForChildDirectedTreatment()` and `setTagForUnderAgeOfConsent()`
* Removed ProGuard rules already provided by the AdMob SDK

## Version 5.16.0
* General improvements and performance enhancements
* Removed support for Native Banner ads
* **Important**: for this adapter version native ads are supported from SDK version 9.6.1 and above

## Version 5.15.0
* Supporting SDK version 1.5.0

## Version 5.14.0
* Supporting SDK version 1.4.0

## Version 5.13.0
* Supporting SDK version 1.3.1

## Version 5.12.0
* Supporting SDK version 1.3.0

## Version 5.11.0
* Supporting SDK version 1.2.1

## Version 5.10.0
* Migrated to Google Ads Next Gen SDK version 1.1.1
* Adaptive banners now use Google's large anchored adaptive size (`getLargeAnchoredAdaptiveBannerAdSize`), replacing the deprecated anchored adaptive API
* **Important**: adaptive banners may be taller than in previous versions. Make sure your banner layout supports the new height before updating

**Important!** The AdMob adapter has migrated from the legacy Google Mobile Ads SDK (`com.google.android.gms:play-services-ads`) to the new Google Ads Next Gen SDK (`com.google.android.libraries.ads.mobile.sdk:ads-mobile-sdk`).

This migration follows Google's recommendation to adopt the modernized SDK architecture.

**Gradle Dependency Change Required:**
```groovy
// Comment out/remove play-services-ads
// implementation 'com.google.android.gms:play-services-ads:x.x.x'

// Add ads-mobile-sdk
implementation 'com.google.android.libraries.ads.mobile.sdk:ads-mobile-sdk:1.1.1'
```

**Migration Requirement:** The Google App ID is no longer read from `AndroidManifest.xml`. Instead, it is passed programmatically during initialization. Publishers must ensure their Google App ID is configured on the LevelPlay platform before upgrading to this adapter version.

---

### ⚠️ Breaking Change – Google Ads SDK Migration

**All adapter releases listed above use the new Google Ads Next Gen SDK (`ads-mobile-sdk`).**  
**All adapter releases listed below used the legacy Google Mobile Ads SDK (`play-services-ads`).**

---

## Version 5.9.0
* Supporting SDK version 25.3.0

## Version 5.8.0
* Supporting SDK version 25.2.0

## Version 5.7.0
* Supporting SDK version 25.1.0

## Version 5.6.0
* Supporting SDK version 25.0.0

## Version 5.5.0
* fixed bug not allowing creative ID collection

## Version 5.4.0
* Supporting SDK version 24.9.0

## Version 5.3.0
* Supporting SDK version 24.8.0

## Version 5.2.0
* Supporting SDK version 24.7.0

## Version 5.1.0
* Supporting SDK version 24.6.0

## Version 5.0.0
* The adapter is compatible with LevelPlay 9.0.0 and above

---

### ⚠️ Breaking Change – Minimum SDK Requirement

**All adapter releases listed **above** this section support LevelPlay SDK 9.0.0 and above only.**  
Adapter releases listed **below this section** continue to support earlier LevelPlay SDK versions.

---

## Version 4.3.53
* Supporting SDK version 24.5.0
* Added Ad Indication for Native Banners

## Version 4.3.52
* Supporting SDK version 24.4.0

## Version 4.3.51
* Supporting SDK version 24.3.0

## Version 4.3.50
* Supporting SDK version 24.2.0
* **Requirements:** Minimum SDK Version 23, Minimum Kotlin version 2.1.0, Minimum Gradle version 7.6.3

## Version 4.3.49
* Fix potential crash for banners

## Version 4.3.48
* Supporting SDK version 23.6.0
* Update setNetworkData method

## Version 4.3.47
* Supporting SDK version 23.5.0

## Version 4.3.46
* Supporting SDK version 23.4.0
* Add protection for banner is null
* **Important!** This adapter is compatible with ironSource SDK 8.4.0 and above

## Version 4.3.45
* Supporting SDK version 23.3.0

## Version 4.3.44
* Supporting SDK version 23.2.0

## Version 4.3.43
* Supporting SDK version 23.0.0

## Version 4.3.42
* Recommended version for Adaptive banner solution
* Minimal required ironSource SDK version 7.8.0

## Version 4.3.41
* Add [content mapping URLs](https://support.google.com/admob/answer/11050896) support using setMetaData API

## Version 4.3.40
* Supporting SDK version 22.6.0

## Version 4.3.39
* Supporting SDK version 22.2.0

## Version 4.3.38
* Support native ads (alpha)
* Compatible with 7.3.1

## Version 4.3.37
* Supporting SDK version 22.1.0
* Native in banners improvements
* Support sharing app's activity on show API

## Version 4.3.36
* Fix potential ANR related to initialization

## Version 4.3.35
* Supporting SDK version 21.5.0
* Support In App Bidding (Beta)
* Update impression data reporting for Rewarded Video and Interstitials
* **Important!** This adapter is compatible with ironSource SDK 7.3.0 and above

## Version 4.3.34
* Supporting SDK version 21.4.0

## Version 4.3.33
* Support native ads for banner

## Version 4.3.31
* Supporting SDK version 21.2.0

## Version 4.3.30
* Supporting SDK version 21.1.0

## Version 4.3.29
* Supporting SDK version 21.0.0

## Version 4.3.28
* Adapter performance improvements

## Version 4.3.27
* Supporting SDK version 20.6.0

## Version 4.3.26
* Fix for a crash introduced in adapter version 4.3.25

## Version 4.3.25
* Add adaptive banner support
* **Important!** This adapter is compatible with ironSource SDK 7.1.14 and above

## Version 4.3.24
* Supporting SDK version 20.5.0

## Version 4.3.23
* Supporting SDK version 20.4.0
* Support Ad Content filtering flag

## Version 4.3.22
* **Important!** This adapter is compatible with ironSource SDK 7.1.10 and above

## Version 4.3.21
* Supporting SDK version 20.2.0

## Version 4.3.20
* Supporting SDK version 20.1.0

## Version 4.3.19
* Supporting SDK version 20.0.0

## Version 4.3.18
* Supporting SDK version 19.8.0

## Version 4.3.17
* Supporting SDK version 19.7.0

## Version 4.3.16
* Improving load performances
* Support yes/no/true/false values for Targeting flags (COPPA and TFUA)

## Version 4.3.15
* Supporting SDK version 19.6.0
* Improving load performances
* Bug fix for Targeting flags reporting (COPPA and TFUA)

## Version 4.3.14
* Supporting SDK version 19.4.0

## Version 4.3.13
* Banner loading improvements

## Version 4.3.12
* Supporting SDK version 19.3.0
* Improve callback reporting

## Version 4.3.11
* Supporting SDK version 19.2.0
* Targeting flags are not case sensitive

## Version 4.3.10
* Adapter released as AAR
* **Important!** This adapter is compatible with ironSource SDK 6.17.0 and above

## Version 4.3.9
* Supporting SDK version 19.1.0
* Add Targeting Support for COPPA and GDPR (TFUA)

## Version 4.3.8
* Supporting SDK version 19.0.1
* Add CCPA Support

## Version 4.3.7
* Supporting SDK version 18.3.0

## Version 4.3.6
* Fixed an edge case which may result with Rewarded Video show fail

## Version 4.3.5
* Supporting SDK version 18.2.0

## Version 4.3.4
* Supporting SDK version 18.1.1
* Supporting new COPPA API
* Synchronization usage improvements
* **Important** As of SDK 18.0.0, AdMob migrated from Android Support Libraries to Jetpack (AndroidX) Libraries. Refer to the [Google Play services release notes](https://developers.google.com/android/guides/releases#june_17_2019) for more information.

## Version 4.3.3
* Supporting SDK version 17.2.0
* Supporting Rewarded Video Multiple Instances

## Version 4.3.2
* Interstitial availability reporting minor bug fix

## Version 4.3.1
* Supporting SDK version 17.1.1
* As of V17.0.0, AdMob's SDK requires publishers to add their AdMob App ID to the application's AndroidManifest. For more information follow [AdMob's integration guide](https://developers.is.com/ironsource-mobile/android/admob-mediation-guide/#step-5), or check out [AdMob's documentation](https://developers.google.com/admob/android/quick-start#update_your_androidmanifestxml).

## Version 4.3.0
* Adjustments to support latest banner enhancements

## Version 4.2.2
* Supporting SDK version 15.0.0

## Version 4.2.1
* Resolved multiple ad units edge case issue

## Version 4.2.0
* Adjustments to support latest banner enhancements

## Version 4.1.6
* Consent API integration

## Version 4.1.5
* Supporting SDK version 12.0.1

## Version 4.1.4
* Adjust Banner mediation core logic – banner refresh rate is now enforced by the mediation layer (Developers should turn off refresh rate at the networks dashboard).
