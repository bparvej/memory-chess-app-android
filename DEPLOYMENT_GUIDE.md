# 🚀 Color Memory Chess - Deployment & Release Guide

This document provides step-by-step instructions for building, signing, and deploying the **Color Memory Chess** Android application (`com.bparvej.memorychess`) to the **Google Play Store**.

---

## 📋 Table of Contents
1. [Prerequisites](#-prerequisites)
2. [Keystore & Signing Credentials](#-keystore--signing-credentials)
3. [AdMob Configuration](#-admob-configuration)
4. [Versioning & Pre-Release Checklist](#-versioning--pre-release-checklist)
5. [Building Signed Production Artifacts](#-building-signed-production-artifacts)
6. [Artifact Output Locations](#-artifact-output-locations)
7. [Google Play Console Deployment Steps](#-google-play-console-deployment-steps)

---

## 🛠️ Prerequisites

Ensure you have the following installed:
* **Android Studio** (2026.2+ or Android Studio Ladybug/Jellyfish/Iguana)
* **JDK:** Java 17
* **Gradle:** 8.x+
* **Compile SDK / Target SDK:** 36 (Android 15+)
* **Min SDK:** 24 (Android 7.0+)

---

## 🔑 Keystore & Signing Credentials

The release keystore is stored at the project root level:

* **Keystore File Location:** `memory-chess-release-key.jks`
* **Keystore Relative Path:** `../memory-chess-release-key.jks` (from `:app` module)
* **Store Password:** `MemoryChess2026!`
* **Key Alias:** `memorychesskey`
* **Key Password:** `MemoryChess2026!`

### Gradle Signing Configuration in `app/build.gradle`:

```groovy
android {
    signingConfigs {
        release {
            storeFile file('../memory-chess-release-key.jks')
            storePassword 'MemoryChess2026!'
            keyAlias 'memorychesskey'
            keyPassword 'MemoryChess2026!'
        }
    }

    buildTypes {
        release {
            signingConfig signingConfigs.release
            minifyEnabled false
            proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 'proguard-rules.pro'
        }
    }
}
```

---

## 📢 AdMob Configuration

AdMob unit IDs are configured in `com.bparvej.memorychess.ads.AdManager`.

### Production AdMob Unit IDs
* **Banner Ad Unit:** `ca-app-pub-3748900654716015/4671903320`
* **Interstitial Ad Unit:** `ca-app-pub-3748900654716015/4604901821`
* **Rewarded Ad Unit:** `ca-app-pub-3748900654716015/6989898721`

### Google Sample Test Unit IDs (for Development/Testing)
* **Test Banner:** `ca-app-pub-3940256099942544/6300978111`
* **Test Interstitial:** `ca-app-pub-3940256099942544/1033173712`
* **Test Rewarded:** `ca-app-pub-3940256099942544/5224354917`

> ⚠️ **Important:** Before generating a Production Release build, ensure `AdManager.java` contains the **Production Unit IDs** and NOT test IDs.

---

## 🔢 Versioning & Pre-Release Checklist

Before creating a new production build, update the version info in `app/build.gradle`:

```groovy
defaultConfig {
    applicationId "com.bparvej.memorychess"
    minSdk 24
    targetSdk 36
    versionCode 5       // Increment +1 for every Play Store submission
    versionName "1.4"   // User-facing version string
}
```

### Pre-Release Checklist:
- [ ] Increment `versionCode` and update `versionName` in `app/build.gradle`.
- [ ] Confirm Production AdMob Unit IDs are set in `AdManager.java`.
- [ ] Run `gradlew app:assembleDebug` or `gradlew test` to verify no compilation errors.
- [ ] Check `AndroidManifest.xml` for appropriate permissions and exported activities.

---

## 📦 Building Signed Production Artifacts

Run the following Gradle commands from the project root terminal or Android Studio terminal:

### 1. Build Signed Android App Bundle (AAB) - *Recommended for Google Play*
```bash
./gradlew app:bundleRelease
```
*(On Windows PowerShell: `.\gradlew.bat app:bundleRelease`)*

### 2. Build Signed Universal APK
```bash
./gradlew app:assembleRelease
```
*(On Windows PowerShell: `.\gradlew.bat app:assembleRelease`)*

---

## 📂 Artifact Output Locations

Upon successful build execution, the generated files will be located at:

* **Signed Android App Bundle (AAB):**
  `app/build/outputs/bundle/release/app-release.aab`

* **Signed Universal APK:**
  `app/build/outputs/apk/release/app-release.apk`

---

## 🌐 Google Play Console Deployment Steps

1. Log into your [Google Play Console](https://play.google.com/console).
2. Select **Color Memory Chess** (`com.bparvej.memorychess`).
3. Navigate to **Testing** -> **Internal testing** or **Production**.
4. Click **Create new release**.
5. Upload the signed `app-release.aab` file (`app/build/outputs/bundle/release/app-release.aab`).
6. Enter the **Release Name** (e.g., `1.4 (5)`).
7. Copy/paste release notes or store listing descriptions from `store_listing_translations.json`.
8. Click **Save** -> **Review release** -> **Start rollout to Production**.

---
*Created for Color Memory Chess Android Development Repository.*
