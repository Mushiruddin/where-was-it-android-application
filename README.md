# WhereWasIt

WhereWasIt is an Android application designed to help you keep track of where you put your belongings. Have you ever put something away for safekeeping and then completely forgotten where that safe place was? WhereWasIt solves this problem by allowing you to snap a photo of the item, snap a photo of its location, and add a quick description.

Built entirely with modern Android development practices, WhereWasIt uses Kotlin, Jetpack Compose for the UI, Room for local data storage, and Coil for image loading.

## Features

- **Add Items**: Take a photo of an item you want to store.
- **Record Location**: Take a photo of the location where you are storing the item.
- **Add Descriptions**: Include a text description of the location for extra context.
- **Search**: Easily search through your saved items by name.
- **Local Storage**: All data is securely stored locally on your device using a Room database.

## Tech Stack & Architecture

- **Language**: [Kotlin](https://kotlinlang.org/)
- **UI Toolkit**: [Jetpack Compose](https://developer.android.com/jetpack/compose) with Material Design 3
- **Local Database**: [Room](https://developer.android.com/training/data-storage/room)
- **Image Loading**: [Coil](https://coil-kt.github.io/coil/)
- **Architecture**: MVVM (Model-View-ViewModel) with Coroutines and Flow for reactive programming.
- **Navigation**: Jetpack Navigation Compose

## Getting Started

### Prerequisites
- Android Studio (Giraffe or newer recommended)
- Minimum SDK: API 24 (Android 7.0)
- Target SDK: API 37

### Installation
1. Clone this repository:
   ```bash
   git clone https://github.com/yourusername/WhereWasIt.git
   ```
2. Open the project in Android Studio.
3. Build and run the app on an emulator or physical device.

## Screenshots

<p align="center">
  <img src="screenshots/Home_Screen.jpeg" width="250" />
  <img src="screenshots/Add_Item_Screen.jpeg" width="250" />
  <img src="screenshots/Item_Details_Screen.jpeg" width="250" />
</p>

## License

This project is open-source and available under the [MIT License](LICENSE).
