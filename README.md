# 💩 Coupoop

**The playful way to keep track together!**

*A fun, real-time shared habit & bowel health tracking app designed for couples and besties.*

[![Android Min SDK](https://img.shields.io/badge/Min%20SDK-24-brightgreen.svg)](https://developer.android.com/about/dashboards)
[![Target SDK](https://img.shields.io/badge/Target%20SDK-37-blue.svg)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-purple.svg)](https://kotlinlang.org/)
[![Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202026.08.00-teal.svg)](https://developer.android.com/jetpack/compose)
[![Firebase](https://img.shields.io/badge/Backend-Firebase-orange.svg)](https://firebase.google.com/)

---

## 📌 Overview

**Coupoop** turns daily bathroom check-ins into a fun, lighthearted experience for couples and close friends. Built natively for Android using modern **Jetpack Compose** and **Firebase**, Coupoop allows paired users to log entries in real-time, track daily streaks, celebrate simultaneous "Sync Moments", view weekly visual recaps, and display quick-log home screen widgets.

---

## ✨ Features

- 💩 **1-Tap & Detailed Logging**: Log instantly with one tap or customize your entry:
  - **Bristol Stool Chart**: Standardized classification (Types 1 to 7).
  - **Mood & Color**: Express how you felt and note physical characteristics.
  - **Volume**: Track sizes ranging from *Small*, *Normal*, *Huge*, to *Gigantic*.
  - **Conditions**: Tag special attributes (*Burning*, *Crampy*, *Double Flush*, *Floating*, *Hard to Pass*, *Gassy*).
- 💌 **Partner Pairing**: Generate and share one-tap invite codes to link up with your partner or bestie seamlessly.
- 🔥 **Streaks & Real-Time Sync**:
  - Track consecutive daily log streaks.
  - Receive real-time push notifications when your partner logs.
  - **Sync Moments**: Special celebrations triggered when both partners log within a 30-minute window!
- 📊 **Weekly Recap & Sharing**: Visual summary cards rendered directly in Compose, exportable and shareable as images.
- 📱 **Home Screen Widgets**: Jetpack Glance powered `QuickLogWidget` and `MinimalLogWidget` for effortless 1-tap logging right from your home screen.
- 💡 **Poop Fact of the Day**: Random fun facts about digestion, biology, and animal trivia to keep you entertained.
- 🎨 **Playful Sticker Theme**: Custom bouncy sticker UI system with **Light**, **Dark**, and **System** theme options.
- ⚡ **Offline-First Support**: Entries are queued locally when offline and automatically synced to Cloud Firestore once connection is restored.
- 🔔 **Inactivity Reminders**: Background WorkManager jobs to remind you if you haven't logged recently.
- 💎 **Premium & Monetization**: Google Play Billing integration to unlock ad-free premium, with Google Mobile Ads (AdMob) and UMP Privacy Consent integration.

---

## 🛠️ Tech Stack & Architecture

Coupoop follows **Clean Architecture** principles separated into **Domain**, **Data**, and **Presentation** layers for maintainability and testability.

| Category | Technology |
| :--- | :--- |
| **Language** | [Kotlin](https://kotlinlang.org/) (JVM 17) |
| **UI Framework** | [Jetpack Compose](https://developer.android.com/jetpack/compose) with Material 3 & Google Fonts |
| **App Widgets** | [Jetpack Glance](https://developer.android.com/jetpack/compose/glance) (`glance-appwidget`) |
| **Backend & Cloud** | [Firebase](https://firebase.google.com/) (Auth, Cloud Firestore, Cloud Storage, Cloud Messaging, Cloud Functions) |
| **Background Processing** | [WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager) (`work-runtime-ktx`) |
| **Image Loading & Animation** | [Coil](https://coil-kt.github.io/coil/) & [Konfetti Compose](https://github.com/DanielMartinus/Konfetti) |
| **Monetization & Privacy** | Google Play Billing (`billing-ktx`), Google Mobile Ads (AdMob), UMP SDK |

---

## 📂 Project Structure

```text
Coupoop/
├── app/                                 # Main Android Application Module
│   └── src/main/java/com/mmushtaq04/coupoop/
│       ├── data/                        # Repositories & Data Sources
│       │   ├── account/                 # Account management & deletion
│       │   ├── ads/                     # AdMob & UMP consent manager
│       │   ├── firebase/                # Auth, Firestore, FCM, Logging, Pairing
│       │   ├── notification/            # Inactivity worker & notification helper
│       │   ├── preferences/             # Theme & local settings storage
│       │   ├── purchase/                # Google Play Billing & Premium state
│       │   └── storage/                 # Firebase Storage integration
│       ├── domain/                      # Domain models & repository interfaces
│       ├── presentation/                # Compose UI Screens & Navigation
│       │   ├── activity/                # History & Activity Feed Screen
│       │   ├── auth/                    # Login & Name Entry Screens
│       │   ├── common/                  # Reusable UI (Stickers, Nav Bar, Cards)
│       │   ├── feed/                    # Main Feed, Recap Cards & Share options
│       │   ├── log/                     # Detailed Log Dialog/Screen
│       │   ├── pairing/                 # Pairing & Invite Flow
│       │   └── settings/                # Settings, Theme picker & Billing
│       ├── ui/theme/                    # Color palette, Shapes, Typography & Theme
│       └── widget/                      # Jetpack Glance Home Screen Widgets
├── firebase/                            # Backend Configuration & Serverless Functions
│   ├── firestore.rules                  # Security rules for Firestore
│   └── functions/                       # Cloud Functions (TypeScript / Node.js)
│       └── index.js                     # FCM notifications & streak sync logic
└── build.gradle.kts                     # Root build configuration
```

---

## 🚀 Getting Started

### Prerequisites

- **Android Studio**: Studio Ladybug (2024.2.1) or newer recommended.
- **JDK**: Java Development Kit 17.
- **Android SDK**: API 37 (Build Tools matching target SDK 37, Min SDK 24).
- **Firebase Project**: A configured Firebase project with Authentication, Firestore, Cloud Messaging, and Cloud Storage enabled.

### Setup Instructions

1. **Clone the repository**:
   ```bash
   git clone https://github.com/mmushtaq04/Coupoop.git
   cd Coupoop
   ```

2. **Configure Firebase**:
   - Create a project in the [Firebase Console](https://console.firebase.google.com/).
   - Enable **Anonymous Authentication** and (optional) **Google Sign-In**.
   - Enable **Cloud Firestore** and **Cloud Messaging (FCM)**.
   - Download `google-services.json` from your Firebase project settings and place it in the `app/` directory:
     ```text
     Coupoop/app/google-services.json
     ```

3. **Deploy Firebase Cloud Functions & Rules (Optional)**:
   - Navigate to the `firebase/functions/` directory:
     ```bash
     cd firebase/functions
     npm install
     firebase deploy --only functions,firestore:rules
     ```

4. **Build the Application**:
   - Open the project in Android Studio.
   - Let Gradle sync complete.
   - Build and run the app on an Android device or emulator running API 24 or higher:
     ```bash
     ./gradlew assembleDebug
     ```

---

## 🧪 Testing & Verification

Run unit tests locally with Gradle:

```bash
./gradlew test
```

To run connected instrumentation tests on a device/emulator:

```bash
./gradlew connectedAndroidTest
```

---

## 🔒 Security & Privacy

- **Firestore Rules**: Restricted so users can only view and edit logs within their active pairing.
- **Privacy Consent**: Integrates Google UMP (User Messaging Platform) for GDPR/CCPA ad transparency compliance.
- **Data Deletion**: Users can leave pairings and permanently delete their account & logs from Settings at any time.

---

## 📄 License

This repository is maintained by [mmushtaq04](https://github.com/mmushtaq04). All rights reserved.
