# SettleUp

**Split expenses fairly, without stress.**

SettleUp is an offline Android app for tracking shared group and trip expenses. Record what each person pays, see the fair share, and get a clear list of who owes whom.

[![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Material 3](https://img.shields.io/badge/Material%203-6750A4)](https://m3.material.io/)
[![MVVM](https://img.shields.io/badge/Architecture-MVVM-2E7D32)](https://developer.android.com/topic/architecture)

## Features

- Create and manage multiple expense groups and trips.
- Add group members and record multiple payments with descriptions.
- Plan trips with a start date, track expenses by day, and adjust trip length.
- Calculate each member's fair share and generate clear payer-to-payee settlements.
- Settle a single trip day or calculate the final settlement for the whole trip.
- Keep groups, members, payments, and trip details stored locally on the device—no account or internet connection required.
- Optionally protect sensitive actions, such as editing or deleting contributions, with a password and recovery key.
- Use a modern Material 3 interface built with Jetpack Compose.

## Screenshots

| Dashboard | Group details | Settlement |
| --- | --- | --- |
| <img src="assets/images/Dashbord.jpeg" alt="SettleUp dashboard" width="220"> | <img src="assets/images/Group.jpeg" alt="Group details with member contributions" width="220"> | <img src="assets/images/settlement.png" alt="Settlement summary showing fair share and payments" width="220"> |

## How to use

1. Create a group or a trip from the dashboard.
2. Open it and add the people sharing expenses.
3. Record each person's payments. For trips, select the day the expense belongs to.
4. Choose **Settle up** to see the fair share and the transactions needed to balance the group. For a trip, settle an individual day or end the trip to calculate the final totals.

## Tech stack

- **Language:** Kotlin
- **UI:** Jetpack Compose and Material 3
- **Architecture:** MVVM with a shared `SettleUpViewModel`
- **Navigation:** Jetpack Compose Navigation
- **Local storage:** JSON in Android `SharedPreferences`
- **Build system:** Gradle with Kotlin DSL
- **Minimum Android version:** Android 7.0 (API 24)
- **Target Android SDK:** 36

## Getting started

### Requirements

- Android Studio
- JDK 17 or newer
- Android SDK 36

### Build and run

1. Clone the repository:

   ```bash
   git clone https://github.com/GeeteshVaity/SettleUp.git
   cd SettleUp
   ```

2. Open the project in Android Studio and let Gradle sync.
3. Select an emulator or Android device running API 24 or newer.
4. Run the `app` configuration.

To build a debug APK from the command line on Windows:

```powershell
.\gradlew.bat assembleDebug
```

The APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

## Project structure

```text
app/src/main/java/com/gdevs/settleup/
├── calculate/       # Fair-share and settlement calculations
├── components/      # Reusable Compose UI components
├── data/            # Local repositories and trip utilities
├── model/           # Groups, people, payments, and transactions
├── navigations/     # Compose navigation
├── screens/         # Dashboard, group, payment, settlement, and settings screens
├── ui/theme/        # Material theme, colors, typography, and shapes
├── viewmodel/       # Shared app state and expense operations
└── MainActivity.kt  # Application entry point
```
