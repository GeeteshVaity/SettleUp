# SettleUp

**Split expenses fairly, without stress.**

SettleUp is an offline Android app for tracking shared group and trip expenses. Record what each person paid, choose who shared that payment, see the fair share, and get a clear list of who pays whom. You can also make a day bill as a PNG image and a full trip receipt as a PDF.

[![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Material 3](https://img.shields.io/badge/Material%203-6750A4)](https://m3.material.io/)
[![MVVM](https://img.shields.io/badge/Architecture-MVVM-2E7D32)](https://developer.android.com/topic/architecture)

## Screenshots

| Dashboard | Trip details | Settlement |
| --- | --- | --- |
| <img src="assets/images/dashboard.jpg" alt="SettleUp dashboard" width="220"> | <img src="assets/images/trip-detail.jpg" alt="Trip details with day total and day bill hint" width="220"> | <img src="assets/images/settlement.jpg" alt="Settlement with Done settlement button" width="220"> |

| Day bill dialog | Day bill PNG |
| --- | --- |
| <img src="assets/images/day-bill-dialog.jpg" alt="Day bill dialog with copy summary and share PNG" width="220"> | <img src="assets/images/day-bill.jpg" alt="Generated day bill PNG with date, payer, reason and amount" width="300"> |

## Features

### Groups, trips, and payments
- Create and manage multiple expense groups and trips.
- Add members and record payments with an amount and a reason.
- Plan trips with a start date, track expenses by day, and add or remove trip days.

### Paid for selected people
- In the add payment dialog, **Paid for** shows a chip for every member. All members are selected by default.
- Tap a chip to remove or add a person. The amount splits equally between the selected people only.
- The payer can pay for others only, or include themselves. At least one person stays selected. **Everyone** resets the choice to all members.
- Settlement, the day bill, and the trip receipt show who shared each payment. Older payments without a choice split between everyone as before.

### Settlements that clear and carry over
- Settle up shows cancelled debts and the payments to make, calculated from each payment's selected people.
- Every **payment to make** card has a **Done settlement** button. It asks **Yes** or **No** only, with no password.
- **Yes** clears that payment from the list and saves it as done.
- In a trip, pending payments from earlier days show on the next day's settlement with **Carried from Day N** and the date of the original payment. A payment cleared on any day is cleared everywhere.

### Day bill as PNG
- Tap the **Day X total** card in a trip to open the day bill.
- The bill shows the trip name, day, date, who paid for what and for whom, the total, and the pending payments for that day.
- **Copy summary** copies the bill text.
- **Share PNG** creates a styled PNG image of the bill (with the date) and opens the Android share sheet.

### Trip receipt as PDF
- Tap **End trip and settle all days**, then confirm to open the trip receipt.
- The receipt shows day-wise total expenses, day-wise who paid what and for whom, the grand total, and a closing note for the end of the trip.
- **Copy receipt** copies the text.
- **Share PDF** creates a multi-page PDF receipt, so long trips are never cut off, and opens the Android share sheet.
- **View final settlement** opens the all-days settlement.

### Design
- Fixed neo-brutalist light theme: yellow dotted background, cream cards, thick ink borders, hard shadows, and the Space Grotesk font.
- New app logo and adaptive launcher icon.
- Single-column layouts, full-width dialog buttons, and text that wraps on whole words.

### Privacy and data
- All groups, members, payments, trip days, and cleared settlements stay on the device in local storage. No account and no internet permission.
- Saves happen in the background and never remove user data automatically.
- Optional password and recovery key protect editing and deleting payments, deleting groups, and changing trip days.
- The About screen shows the developer, portfolio link, Terms & Conditions, and Privacy Policy. Settings has a **Terms & privacy policy** shortcut.

## How to use

1. Create a group or a trip from the dashboard.
2. Open it and add the people sharing expenses.
3. Tap a person to add a payment. For trips, select the day first.
4. In the payment dialog, keep everyone in **Paid for**, or select only the people who shared that payment.
5. Choose **Settle up** (or **Settle Day X** in a trip) to see the payments to make.
6. Tap **Done settlement** on a payment and confirm with **Yes** when it is paid.
7. In a trip, tap the **Day X total** card for the day bill, or end the trip to get the full trip receipt.

## Tech stack

- **Language:** Kotlin
- **UI:** Jetpack Compose and Material 3
- **Architecture:** MVVM with a shared `SettleUpViewModel`
- **Navigation:** Jetpack Compose Navigation
- **Local storage:** JSON in Android `SharedPreferences`
- **Receipts:** Android `Canvas` for PNG day bills and `PdfDocument` for multi-page trip receipt PDFs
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

## GitHub releases

Every push to `master` runs the GitHub Actions workflow: it runs the Android
unit tests, builds a debug-signed APK, and publishes it as an asset on a new
GitHub Release. Release tags use `v1.0.<build number>`; the APK's Android
version code also increases with each workflow run.

The APK uses Android's default debug signing key. A production-signed release
for Google Play or other distribution requires configuring a private signing
key and GitHub Actions secrets.

## Project structure

```text
app/src/main/java/com/gdevs/settleup/
├── calculate/       # Settlement maths, selected-people splits, carry-forward, cleared records
├── components/      # Neo-brutalist UI kit, paid-for selector, day bill and trip receipt dialogs
├── data/            # Local storage, trip dates, bill and receipt text/PNG/PDF makers
├── model/           # Groups, people, payments with participants, cleared transfers, transactions
├── navigations/     # Compose navigation
├── screens/         # Dashboard, group and trip, payment, settlement, settings, about
├── ui/theme/        # Fixed theme, colors, typography, shapes, neo modifiers
├── viewmodel/       # Shared app state and expense operations
└── MainActivity.kt  # Application entry point
```
