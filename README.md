# Namma Raste Health

Namma Raste Health is an Android application developed to track and manage road maintenance in rural areas. The app allows citizens to report road damages directly to local authorities, helping monitor infrastructure health through a digital dashboard and interactive map.

## Key Features

### For Citizens
* **Damage Reporting**: Capture photos of road issues. The app automatically tags GPS location and the nearest road.
* **Road Life-Book**: Access detailed information about registered roads, including contractor name and warranty period.
* **Interactive Map**: Visualize road segments. Roads with reported issues are shown in Red, while healthy or resolved roads are Green.
* **Notifications**: Automated alerts for citizens when their reported issues are fixed.

### For Authorities
* **Dashboard**: Visual overview of total reports, resolved issues, and pending tasks.
* **Issue Management**: Filter reports by pincode and update resolution status.
* **Real-time Alerts**: Notifications when new reports are submitted in the jurisdiction.

## UI and Design
The app uses a consistent Teal-themed user interface built with Material 3 components. It includes custom dark-mode map styling to emphasize road infrastructure segments.

## Technical Stack
* **UI Layer**: Jetpack Compose
* **Language**: Kotlin
* **Database**: Room DB (Local)
* **Maps**: Google Maps SDK for Android
* **Location**: Play Services Fused Location Provider
* **Image Handling**: CameraX and Coil
* **Architecture**: MVVM with Flow and Coroutines

## Project Structure
```text
app/src/main/java/com/mindmatrix/nammaraste/
├── data/                    # Data Layer (Room DB)
│   ├── AppDao.kt            # Data Access Object
│   ├── AppDatabase.kt       # Database Configuration
│   ├── RoadEntity.kt        # Road Segment Entity
│   ├── ContractorEntity.kt  # Contractor Details Entity
│   ├── DamageReportEntity.kt # Damage Report Entity
│   ├── NotificationEntity.kt # App Notifications Entity
│   └── MaintenanceLogEntity.kt # Maintenance History Entity
├── ui/                      # UI Layer (Jetpack Compose)
│   ├── components/          # Reusable UI widgets
│   │   └── BottomNavigationBar.kt
│   ├── screens/             # Application Screens
│   │   ├── DashboardScreen.kt
│   │   ├── GovLoginScreen.kt
│   │   ├── IssueLocationScreen.kt
│   │   ├── IssuesListScreen.kt
│   │   ├── NotificationsScreen.kt
│   │   ├── ProfileScreen.kt
│   │   ├── ProjectInfoScreen.kt
│   │   ├── ReportDamageScreen.kt
│   │   ├── ReportMapScreen.kt
│   │   ├── RoadDetailScreen.kt
│   │   ├── RoadDirectoryScreen.kt
│   │   └── RoleSelectionScreen.kt
│   └── theme/               # Custom Teal Theme & Styling
│       ├── Color.kt
│       ├── Theme.kt
│       └── Type.kt
├── viewmodel/              # Business Logic & State Management
│   ├── MainViewModel.kt    # Main App ViewModel
│   └── UserRole.kt         # Role definitions
└── MainActivity.kt         # Entry point and Navigation Host
```

## Setup Instructions
1. Clone the repository.
2. Add your Google Maps API key to `app.src.main.AndroidManifest.xml` : 
   `MAPS_API_KEY=your_api_key_here`
3. Open the project in Android Studio.
4. Build and run on an Android device (API 24 or higher).

## Project Details
Developed as part of the MindMatrix VTU Internship Program.
* **Student Name**: Sumanth R
* **Project Title**: Namma Raste Health (Infrastructure Maintenance Tracker)

## License
MIT License
