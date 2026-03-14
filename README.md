# EventossYA - Modern Event Management & Digital Ticketing

![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpack-compose&logoColor=white)
![Firebase](https://img.shields.io/badge/Firebase-FFCA28?style=for-the-badge&logo=firebase&logoColor=black)
![Material 3](https://img.shields.io/badge/Material%203-757575?style=for-the-badge&logo=material-design&logoColor=white)

**EventossYA** is a robust, end-to-end event management platform designed to streamline the process of creating events, managing attendees, and validating digital tickets in real-time. Built with a modern Android stack and a serverless backend, it provides a seamless experience for both organizers and attendees.

## 🚀 Key Features

### 🔐 Advanced Authentication
- **Secure Access**: Integration with Google Credential Manager for a modern, frictionless sign-in experience.
- **Role-Based Control**: Granular permissions for **Administrators**, **Staff**, and **Regular Users**.

### 🎫 Digital Ticketing & Google Wallet
- **Smart Tickets**: Automatically generate unique digital tickets with secure QR codes.
- **Google Wallet Integration**: Save tickets directly to Google Wallet for offline access and quick retrieval at event entrances.

### 🔍 Real-time Ticket Validation
- **High-Performance Scanning**: Integrated QR code scanner powered by **CameraX** and **ML Kit**.
- **Instant Verification**: Real-time validation against Firestore database via Cloud Functions to prevent duplicate entries and fraud.

### 🎨 Modern & Accessible UI
- **Jetpack Compose & Material 3**: A clean, responsive, and intuitive interface.
- **Inclusive Design**: Native support for **Dynamic Colors** and **High Contrast** modes to improve accessibility.
- **Inter Font**: Consistent and readable typography.

### 🛠️ Event Management (Admin)
- **Creation Tools**: Dedicated dashboard for administrators to create and manage upcoming events.
- **Attendee Tracking**: Real-time monitoring of ticket usage and attendee lists.

## 🛠️ Tech Stack

- **Frontend (Android)**:
  - **Language**: Kotlin
  - **UI Framework**: Jetpack Compose (Material 3)
  - **Navigation**: Compose Navigation
  - **Asynchronous**: Kotlin Coroutines & Flow
  - **Image/Barcode Processing**: CameraX + Google ML Kit
  - **Local Persistence**: Jetpack DataStore (Preferences)

- **Backend (Firebase)**:
  - **Database**: Cloud Firestore (NoSQL)
  - **Authentication**: Firebase Auth (Email/Pass & Google Identity)
  - **Compute**: Cloud Functions (Node.js)
  - **Analytics**: Firebase Analytics for usage insights

## 📁 Project Structure

```text
├── app/                        # Android Application Module
│   ├── src/main/java/          # Kotlin source code
│   │   └── com.example.eventossya
│   │       ├── data/           # Repositories and Data Sources
│   │       ├── domain/         # Business logic and Models
│   │       ├── network/        # API and Firebase wrappers
│   │       └── ui/             # Compose Screens, ViewModels and Theme
│   └── build.gradle.kts        # App dependencies and config
├── functions/                  # Firebase Cloud Functions (Node.js)
│   ├── index.js                # Backend logic (Wallet integration, Scanning)
│   └── package.json            # Backend dependencies
├── firebase.json               # Firebase configuration
└── firestore.rules             # Database security rules
```

## ⚙️ Installation & Setup

1. **Clone the repository**:
   ```bash
   git clone https://github.com/your-username/eventossYA.git
   ```

2. **Firebase Configuration**:
   - Create a project in the [Firebase Console](https://console.firebase.google.com/).
   - Add an Android app and download the `google-services.json` file.
   - Place `google-services.json` in the `app/` directory.
   - Enable **Authentication**, **Firestore**, and **Cloud Functions**.

3. **Backend Setup**:
   - Navigate to the `functions/` folder.
   - Run `npm install`.
   - Configure your Google Wallet Service Account in `service-account-wallet.json`.
   - Deploy functions using `firebase deploy --only functions`.

4. **Build the Android App**:
   - Open the project in **Android Studio (Ladybug or newer)**.
   - Sync Gradle and run the app on an emulator or physical device.

---

Developed with ❤️ by Jhoiner and the EventossYA Team.
