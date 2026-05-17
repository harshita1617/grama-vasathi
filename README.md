# Grama-Vasathi 🏡 — Rural Homestay App

A native Android application built with **Kotlin**, **Jetpack Compose**, **Firebase Firestore**, and **MVVM architecture** that connects rural homestay hosts with tourists seeking authentic village experiences across India.

## 📋 Features (SRD Mapping)

| Feature | SRD Ref | Description |
|---------|---------|-------------|
| Login/Register | UC-GV-01 | Role-based auth (Host / Guest) |
| Host Checklist | FR-GV-01 | Training checklist with 4 categories × 4 items |
| Readiness Score | FR-GV-02 | Real-time score = (Completed / Total) × 100 |
| Add Homestay | FR-GV-03 | Form with validation (name, location required) |
| View Listings | FR-GV-04 | Grid of homestay cards with images |
| Filter by Activity | FR-GV-05 | Horizontal scrollable filter chips |
| Booking System | FR-GV-06 | Date picker + validation + confirmation |
| Cultural Guide | FR-GV-07 | Accordion sections on rural Indian customs |
| Image Display | FR-GV-08 | Coil-based image loading with fallback |

## 🏗️ Architecture

```
MVVM (Model-View-ViewModel)
├── View Layer (Jetpack Compose Screens)
│   └── Observes StateFlow from ViewModel
├── ViewModel Layer
│   └── Business logic, UI state via StateFlow
├── Repository Layer
│   └── Firestore CRUD operations
└── Data Layer
    └── Firebase Firestore collections
```

**Constraint**: No direct database calls from UI. All data flows through `ViewModel → Repository → Firestore`.

## 📂 Project Structure

```
app/src/main/java/com/gramavasathi/
├── model/
│   ├── User.kt
│   ├── Homestay.kt
│   ├── Booking.kt
│   └── ChecklistItem.kt
├── repository/
│   ├── HomestayRepository.kt
│   ├── BookingRepository.kt
│   └── UserRepository.kt
├── viewmodel/
│   ├── AuthViewModel.kt
│   ├── HomestayViewModel.kt
│   ├── BookingViewModel.kt
│   └── ChecklistViewModel.kt
├── ui/
│   ├── theme/ (Color, Type, Theme)
│   ├── components/ (HomestayCard, FilterChips, ReadinessScoreIndicator)
│   └── screens/ (Login, Home, AddHomestay, Detail, Checklist, Guide, BookingHistory)
├── navigation/
│   ├── Screen.kt
│   └── NavGraph.kt
└── MainActivity.kt
```

## 🚀 Setup Instructions

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or later
- JDK 17
- Android SDK with API 34
- A Firebase project

### Step 1: Clone / Open Project
Open the `grama-vasathi` folder in Android Studio.

### Step 2: Firebase Setup
1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Create a new project (or use existing)
3. Add an Android app with package name: `com.gramavasathi`
4. Download `google-services.json`
5. Place it in the `app/` directory

### Step 3: Firestore Setup
1. In Firebase Console → Firestore Database → Create Database
2. Start in **test mode** for development
3. The app will automatically seed sample data on first run

### Step 4: Build & Run
```bash
# Sync Gradle
./gradlew build

# Run on connected device/emulator
./gradlew installDebug
```

Or simply click **Run ▶** in Android Studio.

## 🎨 Design Theme

| Element | Color | Hex |
|---------|-------|-----|
| Primary (Golden Brown) | 🟤 | `#8B6914` |
| Secondary (Forest Green) | 🟢 | `#2D5016` |
| Tertiary (Terracotta) | 🟠 | `#D4722C` |
| Background (Warm Cream) | 🟡 | `#FDF6E3` |

## 📱 Screens

1. **Login** — Gradient background, role selection (Host/Guest)
2. **Home** — Hero banner, filter chips, homestay card grid
3. **Checklist** — Grouped items with animated circular score
4. **Add Homestay** — Validated form with activity multi-select
5. **Detail** — Full image, description, activities, booking section
6. **Cultural Guide** — Expandable accordion sections
7. **Booking History** — Status-coded booking cards

## 🔧 Tech Stack

| Technology | Purpose |
|-----------|---------|
| Kotlin 1.9.24 | Primary language |
| Jetpack Compose (BOM 2024.05.00) | Declarative UI |
| Material 3 | Design system |
| Firebase Firestore | Cloud database |
| Coil 2.6.0 | Image loading |
| Navigation Compose 2.7.7 | Screen routing |
| ViewModel + StateFlow | State management |

## 📄 License

This project is developed as part of an academic submission for the Grama-Vasathi project (SRD-GV-001).
