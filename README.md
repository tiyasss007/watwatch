# ⚡ WattWatch — Campus Energy Wastage Reporting App

**WattWatch** is a native Android application built with **Kotlin** and **Jetpack Compose** that empowers university students to report, track, and help eliminate unnecessary electricity usage across campus hostels and academic blocks.

---

## 📱 Overview

Lights, fans, and air conditioners left running in empty classrooms, corridors, and hostel common areas lead to significant daily energy waste. WattWatch bridges the gap between students and campus maintenance by making energy-wastage reporting fast, structured, and actionable—automatically routing alerts to the appropriate hostel warden or block supervisor.

<img width="332" height="710" alt="Screenshot 2026-11-23 at 12 31 09 PM" src="https://github.com/user-attachments/assets/8307bb61-2941-44ef-a1d5-59aeae946052" />

---

## ✨ Key Features

* **Student & Warden Authentication:** Secure sign-up and login flow tailored for campus residents and staff.
* **Quick Wastage Reporting:** Log energy wastage in seconds by selecting the exact **Hostel / Academic Block**, floor/room number, and appliance type (Lights, Fans, AC, Water Coolers, etc.).
* **Photo Proof Attachment:** Capture and attach real-time evidence directly through the app to verify reported incidents.
* **Automated Warden Notifications:** Automatically triggers alerts/notifications to the assigned hostel warden or maintenance team upon report submission.
* **Live Report Tracking:** View submitted reports and monitor resolution status (`Pending`, `In Progress`, `Resolved`).
* **Modern Jetpack Compose UI:** Built using Material 3 guidelines with clean, responsive layouts and intuitive navigation.

---

## 🛠️ Tech Stack

* **Language:** Kotlin
* **UI Toolkit:** Jetpack Compose (Material 3)
* **Architecture:** MVVM (Model-View-ViewModel)
* **Navigation:** Jetpack Navigation Compose
* **Backend & Auth:** Firebase Authentication / Cloud Firestore / Cloud Storage *(update if using a custom REST backend)*
* **IDE:** Android Studio

---

## 📂 Project Structure

```text
app/src/main/java/com/tiyas/wattwatch/
├── ui/
│   ├── theme/          # Color palette, typography, and Material 3 theme
│   ├── auth/           # Login and Registration screens
│   ├── home/           # Dashboard and active energy reports feed
│   ├── report/         # Wastage submission form & camera/image upload
│   └── profile/        # User details, report history, and settings
├── model/              # Data classes for Reports, Users, and Blocks
├── viewmodel/          # State management and business logic
└── MainActivity.kt     # Entry point and NavHost setup
