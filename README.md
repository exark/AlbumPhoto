# Gallery Vault

A modern, production-grade Android photo & video gallery application for Android 13+ (API 33+). Built with Kotlin, Jetpack Compose, and following Clean Architecture principles.

## Features

### Media Management
- **Timeline View**: Display photos and videos in a chronological timeline with date grouping
- **Albums**: Browse media organized by physical folders (MediaStore buckets)
- **Favorites**: Quick access to favorited media items
- **Video Support**: Duration badges on video thumbnails

### Actions
- **Multi-selection**: Select multiple items for batch operations
- **Share**: Share media via Android's share sheet
- **Delete**: Move to trash or permanent deletion with system confirmation
- **Rename**: Rename media files
- **Move**: Copy media to selected folders via SAF directory picker

### Trash System
- **App-level Trash**: User-selected trash folder via SAF
- **Restore**: Restore deleted items from trash
- **Permanent Delete**: Permanently remove items
- **Auto-cleanup**: Configurable automatic cleanup using WorkManager

### Security
- **Album Lock**: Lock specific albums with biometric or PIN
- **Biometric Authentication**: Fingerprint/Face unlock
- **PIN Fallback**: Secure PIN with hashing and salting
- **Encrypted Storage**: PIN stored using EncryptedSharedPreferences

## Tech Stack

| Category | Technology |
|----------|------------|
| Language | Kotlin |
| UI | Jetpack Compose |
| Architecture | MVVM + Clean Architecture |
| Async | Kotlin Coroutines + Flow |
| DI | Hilt |
| Database | Room |
| Image Loading | Coil |
| Background Tasks | WorkManager |
| Media Access | MediaStore |
| File Operations | SAF + DocumentFile |
| Security | BiometricPrompt + EncryptedSharedPreferences |
| Navigation | Navigation Compose (Type-Safe) |

## Architecture

```
app/
├── core/
│   ├── dispatchers/     # Coroutine dispatcher abstraction
│   ├── permissions/     # Permission helpers
│   ├── security/        # Biometric and PIN security helpers
│   └── util/            # Utility classes (DateUtils, FileUtils, Result)
├── data/
│   ├── datasource/      # MediaStore and SAF data sources
│   ├── local/
│   │   ├── dao/         # Room DAOs
│   │   ├── database/    # Room database
│   │   ├── datastore/   # DataStore preferences
│   │   └── entity/      # Room entities
│   └── repository/      # Repository implementations
├── di/                  # Hilt dependency injection modules
├── domain/
│   ├── model/           # Domain models
│   ├── repository/      # Repository interfaces
│   └── usecase/         # Use cases
├── presentation/        # ViewModels and UI state
├── ui/
│   ├── components/      # Reusable Compose components
│   ├── navigation/      # Navigation routes and host
│   ├── screens/         # Screen composables
│   └── theme/           # Material 3 theme
└── worker/              # WorkManager workers
```

## Requirements

- **Min SDK**: 33 (Android 13)
- **Target SDK**: 35 (Android 15)
- **Compile SDK**: 35

## Permissions

```xml
<uses-permission android:name="android.permission.READ_MEDIA_IMAGES" />
<uses-permission android:name="android.permission.READ_MEDIA_VIDEO" />
<uses-permission android:name="android.permission.READ_MEDIA_VISUAL_USER_SELECTED" />
<uses-permission android:name="android.permission.ACCESS_MEDIA_LOCATION" />
```

## Building

1. Clone the repository
2. Open in Android Studio (Hedgehog or later recommended)
3. Sync Gradle files
4. Build and run on a device/emulator with API 33+

```bash
./gradlew assembleDebug
```

## Key Features Implementation

### MediaStore Integration
- Queries both images and videos from MediaStore
- Filters hidden folders (starting with ".")
- Groups media by date for timeline view
- Retrieves album information from bucket data

### SAF (Storage Access Framework)
- User-selectable trash folder with persistent permissions
- File copy operations for move functionality
- Cross-app file access for trash storage

### Security
- PIN hashed with SHA-256 and 10,000 iterations
- Random salt generation for each PIN
- EncryptedSharedPreferences for secure storage
- BiometricPrompt with PIN fallback

### WorkManager
- Daily trash cleanup worker
- Battery-friendly constraints
- Configurable cleanup period (7-90 days)

## Screens

1. **Timeline**: Chronological media grid with date headers
2. **Albums**: Grid of album cards with cover images
3. **Album Detail**: Media grid for specific album
4. **Favorites**: Grid of favorited media
5. **Viewer**: Full-screen media viewer with zoom/pan
6. **Trash**: Deleted items with restore/delete options
7. **Settings**: App configuration
8. **Lock Screen**: PIN/biometric authentication

## License

This project is for demonstration purposes.
