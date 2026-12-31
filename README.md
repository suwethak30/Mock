# Duevia

Native Android (Java / XML) deadline and reminder manager for tracking bills, subscriptions, personal tasks, and government service renewals.

## Project Details
- **Application Name:** Duevia
- **Application ID:** `com.duevia.app`
- **Language:** Java (with Material 3 XML layouts)
- **Min SDK:** 24
- **Target / Compile SDK:** 36
- **Build System:** Gradle 9.5.0 + AGP 9.3.1 (Version Catalog)

## Implemented Features
- **5-Tab Navigation:** Home, Explore Services, My Deadlines, Notifications, and Profile (`BottomNavigationView` with back-stack handling).
- **Home Dashboard:** Time-aware welcome greeting, summary card, live statistics (`Due Today`, `Overdue`, `Completed`), quick-action shortcuts, and grouped deadline cards.
- **Explore Services & Details:** Searchable, filterable government services catalog (`Tax & Finance`, `Identity`, `Transport`, `Utilities`) with dedicated detail pages (eligibility, required documents, application steps, and official portal links).
- **Persistent SQLite Storage:** `DeadlineDatabaseHelper` (`duevia.db`) supporting permanent create, read, edit, status-sync, and delete operations.
- **Date-Based Reminders:** `AlarmManager` 9:00 AM reminders, foreground in-app popups on due dates, background `NotificationCompat` alerts with `TaskStackBuilder` navigation, and `BOOT_COMPLETED` rescheduling.
- **Profile, Settings & Help:** Editable user details (`SharedPreferences`), reminder toggle, system/light/dark appearance selector, summary sharing, and Help & About guide.

## Testing & Final Release APK
```powershell
# Run JVM unit tests, build androidTest APK, and build signed release APK
.\gradlew.bat testDebugUnitTest assembleDebugAndroidTest assembleRelease --no-daemon
```
- **Signed Release APK:** `app/build/outputs/apk/release/app-release.apk`
