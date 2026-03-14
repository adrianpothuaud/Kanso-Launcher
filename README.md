# Kanso Launcher

A modern, minimalist Android home screen launcher built with Jetpack Compose and Material3.

## Features

- **Grouped App Layout**: Organize apps in named groups displayed as horizontal scrollable rows
- **Vertical Navigation**: Groups are listed vertically with a `LazyColumn` for smooth scrolling
- **Edit Mode**: Create, rename, reorder, and delete groups; remove apps from groups
- **App Search**: Swipe up to open search overlay; search by app name
- **Launch Apps**: Tap any app icon to launch it
- **Persistent Layout**: Group configuration saved in a Room database
- **Material3 Design**: Dynamic color support, dark/light theme
- **Full Launcher Replacement**: Handles `ACTION_MAIN` + `CATEGORY_HOME` intents

## Architecture

- **Language**: Kotlin
- **UI**: Jetpack Compose
- **Architecture**: MVVM (ViewModel + StateFlow)
- **Database**: Room (SQLite)
- **Image Loading**: Coil
- **Min SDK**: 21 (Android 5.0)
- **Target SDK**: 35 (Android 15)

## Project Structure

```
app/src/main/java/com/kanso/launcher/
├── MainActivity.kt                  # Entry point
├── data/
│   ├── db/
│   │   ├── AppDatabase.kt           # Room database
│   │   ├── GroupDao.kt              # Group DAO
│   │   └── GroupAppDao.kt           # Group-App DAO
│   ├── model/
│   │   ├── GroupEntity.kt           # Room entity for groups
│   │   └── GroupAppEntity.kt        # Room entity for app-group mappings
│   └── repository/
│       ├── LauncherModels.kt        # UI data models (AppInfo, Group, GroupApp)
│       └── LauncherRepository.kt    # Data access layer
├── ui/
│   ├── theme/
│   │   ├── Color.kt                 # Color definitions
│   │   ├── Theme.kt                 # Material3 theme
│   │   └── Type.kt                  # Typography
│   ├── components/
│   │   ├── AppItem.kt               # Single app icon + label
│   │   ├── GroupSection.kt          # Group title + horizontal app row
│   │   ├── SearchBar.kt             # Search input component
│   │   ├── GroupDialogs.kt          # Create/rename group dialogs
│   │   └── AddAppDialog.kt          # Add app to group dialog
│   └── screen/
│       ├── HomeScreen.kt            # Main launcher screen
│       └── SettingsScreen.kt        # Settings screen
└── viewmodel/
    └── LauncherViewModel.kt         # App state + business logic
```

## UI Structure

```
HomeScreen
  Scaffold
    FABs (Settings, Edit Mode)
    Box
      SearchOverlay (swipe-up gesture)
        SearchBar
        LazyColumn (search results)
      LazyColumn (groups)
        GroupSection (for each group)
          Row (group title + edit controls)
          LazyRow (app icons)
            AppItem (icon + label)
        Button (Create New Group, edit mode only)
```

## Getting Started

### Prerequisites

- Android Studio Ladybug (2024.2+)
- JDK 17+
- Android SDK (API 21–35)

### Build

```bash
./gradlew assembleDebug
```

### Set as Default Launcher

After installing, go to **Settings → Apps → Default Apps → Home App** and select **Kanso Launcher**.

## How to Use

1. **Launch apps**: Tap on any app icon in a group
2. **Search**: Swipe up from the home screen to open search
3. **Edit mode**: Tap the ✏️ FAB to enter edit mode
4. **Create group**: In edit mode, tap "Create New Group"
5. **Add apps**: In edit mode, tap ➕ next to a group name
6. **Remove apps**: In edit mode, tap ✕ on an app icon
7. **Rename group**: In edit mode, tap ✏️ next to a group name
8. **Reorder groups**: In edit mode, use ↑/↓ arrows
9. **Delete group**: In edit mode, tap 🗑️ next to a group name
10. **Settings**: Tap the ⚙️ FAB

## License

MIT
