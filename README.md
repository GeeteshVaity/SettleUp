# SettleUp

**Split expenses fairly, without stress.**

SettleUp is a modern Android application built with **Kotlin** and **Jetpack Compose** that simplifies the process of splitting bills and expenses among friends. Whether it's a trip, a dinner, or shared household costs, SettleUp calculates the most efficient way to settle debts so everyone is square.

## 📱 Features

* **Dynamic Group Size**: Easily set up a group with a custom number of people (minimum 2).
* **Name Customization**: Personalize the experience by entering names for all group members.
* **Expense Tracking**: Add multiple payments for each individual.
* **Fair Share Calculation**: Automatically calculates the "fair share" (average) that everyone should have paid.
* **Smart Settlement Algorithm**: Uses a greedy algorithm to minimize the number of transactions required to settle up.
* **Clear Results**: view a clean summary of "Who pays Whom" to settle all debts.
* **Modern UI**: Built with Material Design 3 and Jetpack Compose for a sleek, dark/light theme-aware interface.

## 🛠️ Tech Stack

* **Language**: [Kotlin](https://kotlinlang.org/)
* **UI Framework**: [Jetpack Compose](https://developer.android.com/jetpack/compose) (Material 3)
* **Architecture**: MVVM (Model-View-ViewModel)
* **Navigation**: [Jetpack Compose Navigation](https://www.google.com/search?q=https://developer.android.com/guide/navigation/navigation-compose)
* **Build System**: Gradle (Kotlin DSL)
* **Minimum SDK**: 24 (Android 7.0)
* **Target SDK**: 36

## 🚀 Getting Started

### Prerequisites

* Android Studio Ladybug (or newer recommended)
* JDK 17 or higher

### Installation

1. **Clone the repository**
```bash
git clone https://github.com/yourusername/settleup.git
cd settleup

```


2. **Open in Android Studio**
* Launch Android Studio.
* Select "Open" and navigate to the cloned directory.


3. **Build the Project**
* Let Gradle sync the dependencies.
* Click the **Run** button (green play icon) to build and deploy the app to an emulator or physical device.



## 📖 Usage Guide

1. **Home Screen**: Enter the number of people in your group (e.g., 3) and click "Continue".
2. **Name Entry**: Enter the names of the people involved (e.g., Alice, Bob, Charlie).
3. **Add Payments**:
* Tap on a person's card to add an expense they paid for.
* You can add multiple payments per person.
* Expand the card to view or delete specific payment entries.


4. **Settle Up**: Click the "Settle up" button to view the results.
5. **Settlement Screen**:
* **Fair Share**: See the average amount each person should have spent.
* **Transactions**: View the calculated list of payments (e.g., "Alice pays Bob ₹150") to balance the group.



## 📂 Project Structure

```text
com.gdevs.settleup
├── components         # Reusable UI components (PersonCard, AddPaymentDialog)
├── model              # Data classes (Person, Payment, Transaction)
├── navigations        # AppNavHost and navigation logic
├── screens            # Main screens (Home, NameEntry, PaymentEntry, Settlement)
├── ui.theme           # Theme definitions (Color, Type, Shape)
├── viewmodel          # SettleUpViewModel (Business logic & state management)
└── MainActivity.kt    # Entry point

```

## 🤝 Contributing

Contributions are welcome! If you have suggestions for improvements or bug fixes:

1. Fork the repository.
2. Create a new branch (`git checkout -b feature/AmazingFeature`).
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`).
4. Push to the branch (`git push origin feature/AmazingFeature`).
5. Open a Pull Request.

## 📄 License

This project is licensed under the [MIT License](https://www.google.com/search?q=LICENSE) - see the https://www.google.com/search?q=LICENSE file for details.

---

*Developed with ❤️ by GDevs*
