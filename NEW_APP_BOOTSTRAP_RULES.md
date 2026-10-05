# NEW_APP_BOOTSTRAP_RULES.md
> **AI Agent Project Bootstrap Rules & Blueprint**  
> Use these guidelines when initializing and building new Android applications.

---

## 🏗️ 1. Architecture & Tech Stack

### Core Architecture
- **UI Framework**: Modern **Jetpack Compose** with Material 3 design system.
- **Pattern**: **MVVM + Clean Architecture** (separated into `domain`, `data`, and `presentation` packages).
- **Single Activity**: Single `MainActivity` hosting Compose screens with state hoisting and edge-to-edge layout (`enableEdgeToEdge()`).
- **Gradle Version Catalog**: Centralized dependency management via `gradle/libs.versions.toml`.

### Reference Version Catalog (`libs.versions.toml`)
```toml
[versions]
agp = "9.2.1"
kotlin = "2.4.20"
googleServicesPlugin = "4.5.0"

coreKtx = "1.19.0"
appcompat = "1.8.0"
activityCompose = "1.13.0"
composeBom = "2026.08.00"
firebaseBom = "33.9.0"
billingKtx = "8.0.0"
playServicesAds = "23.4.0"
playServicesAuth = "21.3.0"
glanceAppwidget = "1.2.0"
playReview = "2.0.2"
coreSplashscreen = "1.2.0"
workRuntimeKtx = "2.9.1"
konfetti = "2.0.4"
coil = "2.6.0"

[libraries]
androidx-appcompat = { module = "androidx.appcompat:appcompat", version.ref = "appcompat" }
androidx-core-ktx = { module = "androidx.core:core-ktx", version.ref = "coreKtx" }
androidx-compose-bom = { module = "androidx.compose:compose-bom", version.ref = "composeBom" }
androidx-activity-compose = { module = "androidx.activity:activity-compose", version.ref = "activityCompose" }
androidx-compose-ui = { module = "androidx.compose.ui:ui" }
androidx-compose-ui-tooling = { module = "androidx.compose.ui:ui-tooling" }
androidx-compose-ui-tooling-preview = { module = "androidx.compose.ui:ui-tooling-preview" }
androidx-compose-material3 = { module = "androidx.compose.material3:material3" }
androidx-compose-material-icons-core = { module = "androidx.compose.material:material-icons-core" }
billing-ktx = { module = "com.android.billingclient:billing-ktx", version.ref = "billingKtx" }
firebase-bom = { module = "com.google.firebase:firebase-bom", version.ref = "firebaseBom" }
firebase-auth-ktx = { module = "com.google.firebase:firebase-auth-ktx" }
firebase-firestore-ktx = { module = "com.google.firebase:firebase-firestore-ktx" }
firebase-storage-ktx = { module = "com.google.firebase:firebase-storage-ktx" }
firebase-messaging = { module = "com.google.firebase:firebase-messaging" }
play-services-ads = { module = "com.google.android.gms:play-services-ads", version.ref = "playServicesAds" }
play-services-auth = { module = "com.google.android.gms:play-services-auth", version.ref = "playServicesAuth" }
glance-appwidget = { module = "androidx.glance:glance-appwidget", version.ref = "glanceAppwidget" }
glance-material3 = { module = "androidx.glance:glance-material3", version.ref = "glanceAppwidget" }
play-review-ktx = { module = "com.google.android.play:review-ktx", version.ref = "playReview" }
androidx-core-splashscreen = { module = "androidx.core:core-splashscreen", version.ref = "coreSplashscreen" }
androidx-work-runtime-ktx = { module = "androidx.work:work-runtime-ktx", version.ref = "workRuntimeKtx" }
konfetti-compose = { module = "nl.dionsegijn:konfetti-compose", version.ref = "konfetti" }
coil-compose = { module = "io.coil-kt:coil-compose", version.ref = "coil" }
```

---

## 🔑 2. Firebase & Authentication Strategy

> **CRITICAL RULE FOR AI AGENT**:
> Before adding Firebase Auth or setting up Firebase backend schemas, **ALWAYS confirm with the user first** regarding authentication requirement (Anonymous, Google Sign-In, Email/Password) and database needs.

- Use **Firebase BOM** (`33.9.0`+) for Firebase dependencies.
- **FCM Push Notifications**:
  - Custom `FirebaseMessagingService` for receiving messages in foreground and background.
  - Notification Channels setup (`IMPORTANCE_HIGH` for activity, `IMPORTANCE_DEFAULT` for reminders).
  - Check and request runtime permission `POST_NOTIFICATIONS` on Android 13+ (API 33+).

---

## 💰 3. Monetization Framework (Ads + In-App Purchases)

### Google Mobile Ads (AdMob)
- Initialize AdMob in `MainActivity`.
- Add Banner Ads to primary screens (e.g. Settings, Feed).
- Schedule Interstitial Ads between natural user actions with frequency capping.
- **Auto-Gate Ads**: Wrap all ad displays with `if (!PremiumManager.isPremium(context))`.

### In-App Purchases (Google Play Billing 8.0.0+)
- Include `<uses-permission android:name="com.android.vending.BILLING" />` in `AndroidManifest.xml`.
- Implement `PremiumManager` for purchasing product `premium_remove_ads`.
- **CRITICAL**: Implement **Purchase Acknowledgment** (`acknowledgePurchase`) immediately upon purchase completion to prevent Google Play auto-refunds after 3 days.
- Automatically sync/restore purchases on app start via `syncWithGooglePlay()`.

---

## 🎛️ 4. Settings Screen Blueprint

Every new app must feature a standard Settings Screen containing:
1. **Theme Mode Selector**: System Default, Light Mode, Dark Mode (persisted locally).
2. **Monetization Banner & Action**:
   - *"Unlock Premium / Remove Ads"* button when free.
   - *"Premium Active"* status indicator when purchased.
3. **Account & Privacy Management**:
   - Sign Out option.
   - Mute/Unmute Notification preference toggle.
   - **Delete Account** button with confirmation dialog and Firestore/Auth cleanup.
4. **App Version & Info**: Display app version name and build number from `BuildConfig`.

---

## 📱 5. Home Screen Widgets (Jetpack Glance)

Provide two Home Screen Widgets using Jetpack Glance:
1. **Full Card Action Widget**:
   - 2x1 or 2x2 rounded container badge with icon, title, and quick action subtitle.
2. **Minimal 1x1 Icon Button Widget**:
   - Compact circular 1x1 shortcut button with icon/emoji only (no text labels).
3. **Intent Handling**:
   - Widget taps open `MainActivity` with intent extra (`quick_action` = true) to execute rapid background tasks.

---

## ⭐ 6. Google Play In-App Rating Prompt

- Implement `RatingManager` using `com.google.android.play:review-ktx`.
- Request in-app review dialog after significant positive user moments (e.g. completed task, streak milestone).
- Enforce frequency capping (e.g., minimum 3 days between prompts, max 3 times total).

---

## ⏰ 7. Engagement & Retention Notifications (WorkManager)

- Add `androidx.work:work-runtime-ktx`.
- Implement `InactivityNotificationWorker` to schedule retention reminders (e.g., 24 hours of inactivity).
- Create a **Pool of 5–7 Varied & Fun Messages** and pick `REMINDER_MESSAGES.random()` when triggered.
- **Reset Timer**: Reschedule the `OneTimeWorkRequest` with `ExistingWorkPolicy.REPLACE` every time the user completes a core action or opens the app.

---

## 🌐 8. Localization & Store Listing

- Support multi-language strings files (`values/strings.xml`, `values-ar`, `values-es`, `values-fr`, `values-hi`, `values-ru`, `values-zh`).
- Maintain a `STORE_LISTING.md` file in the project root containing Play Store copy and formatted release notes:
```xml
<en-US>
- Release notes for English
</en-US>
<ar>
- Release notes for Arabic
</ar>
```

---

## ✅ Checklist for Agent when Starting a New App
1. [ ] Create `gradle/libs.versions.toml` with referenced versions.
2. [ ] Ask user to confirm Firebase Auth and Database choice.
3. [ ] Set up Clean Architecture package structure (`data`, `domain`, `presentation`).
4. [ ] Configure `MainActivity` with edge-to-edge Compose theme.
5. [ ] Implement `SettingsScreen` (Theme selector, Premium upgrade, Account deletion).
6. [ ] Implement `PremiumManager` (Billing 8.0.0+ with purchase acknowledgment) & `AdMobManager`.
7. [ ] Implement `RatingManager` for Google Play Review prompt.
8. [ ] Implement Jetpack Glance AppWidgets (Full Card + Minimal 1x1 Button).
9. [ ] Implement WorkManager retention notification worker with message pool.
10. [ ] Audit strings across localized language files.
