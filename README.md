# 1. DUEVIA

> **Tagline:** *"Never Miss a Government Deadline."*

[![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)](https://developer.android.com)
[![Language](https://img.shields.io/badge/Language-Java%20%2F%20XML-ED8B00?logo=openjdk&logoColor=white)](https://www.java.com)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0)-blue)](https://developer.android.com/about/versions/nougat)
[![Target SDK](https://img.shields.io/badge/Target%20SDK-36-brightgreen)](https://developer.android.com/sdk)
[![Storage](https://img.shields.io/badge/Storage-SQLite%20%2B%20SharedPreferences-003B57?logo=sqlite&logoColor=white)](https://www.sqlite.org)

---

## 2. App Name and APK File Name

| Attribute | Value |
| :--- | :--- |
| **Project Title** | DUEVIA |
| **App Name** | Duevia |
| **Application ID** | `com.duevia.app` |
| **APK File Name** | `Duevia.apk` (built by Gradle at `app/build/outputs/apk/release/app-release.apk`) |
| **Repository** | `https://github.com/suwethak30/Mock.git` |
| **Branch** | `main` |

---

## 3. Tagline

> **"Never Miss a Government Deadline."**

---

## 4. Project Overview

**Duevia** is a native Android (Java / XML) application built with Material Design 3 that combines a structured **Government Services Directory** with an offline-first **Deadline & Reminder Manager**. Citizens can browse key government procedures (taxation, identity renewals, vehicle/transport compliance, and civic utilities), review eligibility, required documents, and step-by-step instructions, and save personal or government deadlines into a local SQLite database with automatic status updates and date-based `AlarmManager` reminders.

---

## 5. Problem Statement

Tracking government procedures, statutory filings, and recurring civic obligations is error-prone because essential information is fragmented across multiple portals and documents:

1. **Scattered Service Guidance:** Eligibility rules, required documents, and submission steps for income tax, property tax, passport renewal, national ID updates, and vehicle registration live on separate department websites.
2. **Missed Due Dates & Penalties:** Without a centralized calendar and timely alerts, citizens frequently miss renewal windows or payment deadlines, leading to late fees or expired documents.
3. **No Unified Status Tracking:** Generic to-do apps do not automatically classify deadlines into **Due Today**, **Overdue**, **Upcoming**, and **Completed** states or pair them with category-based filtering and official portal references.

---

## 6. Proposed Solution

Duevia unifies **guidance** and **tracking** inside a single offline-capable Android application:

- **Explore Services Hub:** Organizes government services into clear categories (`Tax & Finance`, `Identity`, `Transport`, `Utilities`) with search, category chips, and dedicated `ServiceDetailActivity` screens containing eligibility, required documents, numbered steps, and official website links.
- **Persistent SQLite Deadline Tracker:** Stores every deadline locally in `duevia.db` (`DeadlineDatabaseHelper`) with title, category, description, due date, priority (`Low`, `Medium`, `High`), notes, and status.
- **Automatic Status Synchronization:** Evaluates each active deadline against the current calendar date whenever records are inserted, edited, or loaded, keeping **Due Today**, **Overdue**, **Upcoming**, and **Completed** sections accurate without manual intervention.
- **Dual-Mode Date Reminders:** Uses `AlarmManager` (`9:00 AM` on the due date) to show **in-app popup dialogs** when Duevia is open in the foreground and **system notifications** (`NotificationCompat`) when Duevia is in the background, plus `BOOT_COMPLETED` rescheduling after device restarts.

---

## 7. Objectives

1. Provide a clean, Material 3 native Android interface in **Java and XML** with full Light and Dark theme support.
2. Centralize government service categories, descriptions, eligibility, required documents, application steps, and official portal URLs.
3. Implement permanent local persistence using **SQLite** (`SQLiteOpenHelper`) and **SharedPreferences** so user data remains private and available offline.
4. Automate deadline status classification (**Due Today**, **Overdue**, **Upcoming**, **Completed**) and live dashboard statistics.
5. Deliver reliable date-based reminders via `AlarmManager` with foreground popups, background notifications, and boot persistence.
6. Ensure high UI responsiveness (off-main-thread database queries with `LinearProgressIndicator` loading states), accessibility (`48dp` touch targets, `accessibilityHeading` semantics), and thorough input validation.

---

## 8. Key Features

| Feature Area | Implemented Capabilities |
| :--- | :--- |
| **Home Dashboard** | Time-of-day welcome greeting (`Good morning` / `Good afternoon` / `Good evening`), today's date, hero summary card, live 3-column stats (`Due Today`, `Overdue`, `Completed`), 4 quick-action shortcuts (`Add Due`, `Explore`, `Deadlines`, `Alerts`), and **All Saved Deadlines** grouped by status. |
| **Explore Services** | Searchable catalog of 6 government services (`Income Tax Filing`, `Property Tax Payment`, `Passport Renewal`, `National ID & Address Update`, `Driver's License & Vehicle Renewal`, `Electricity & Water Utilities`), category filter chips, and a **Useful References** card. |
| **Service Details** | Dedicated `ServiceDetailActivity` showing overview card, **Eligibility**, **Required Documents**, **Application Steps**, agency name, and **Open Official Website** button (`Intent.ACTION_VIEW` with fallback handling). |
| **Add & Edit Deadline Form** | `AddDeadlineActivity` with **Title**, **Category** dropdown, **Description**, **Deadline Date** (`MaterialDatePicker`), **Priority** chips (`Low`, `Medium`, `High`), **Notes**, and inline validation. |
| **My Deadlines** | Clearable search bar (matches title, category, description, notes, date), status filter chips (`All`, `Due Today`, `Upcoming`, `Overdue`, `Completed`), category filter chips, grouped sections, and tap actions (**Edit**, **Mark Paid / Mark Upcoming**, **Delete** with confirmation dialog). |
| **Notifications & Reminders** | `NotificationsFragment` with `Active Reminders` / `All` chips and 1-tap **Mark Completed** / **Reopen** synced with SQLite and `AlarmManager`. Date-based `9:00 AM` alarms trigger in-app popups in foreground or `NotificationCompat` alerts in background. |
| **Profile & Settings** | Editable user display name and email/note (`SharedPreferences`), live `Active` / `Completed` / `Alerts` counters, **Reminder Notifications** master switch, **Appearance** selector (`Follow System`, `Light Mode`, `Dark Mode`), **Share Deadlines Summary**, **Data & Privacy** dialog, and **Help & About** screen. |
| **Help & About** | Dedicated `HelpAboutActivity` presenting **App Purpose**, 5-step **Usage Instructions**, and **Useful Reference Information**. |

---

## 9. Target End Users

- **Citizens & Residents:** Individuals managing personal tax filings, passport renewals, ID/KYC updates, driver's license/vehicle renewals, and utility bills.
- **Students & Working Professionals:** Users who need a lightweight, offline-ready reminder tool for recurring bills, subscriptions, and official document deadlines.
- **Families & Caregivers:** People tracking household utility payments and municipal assessments on behalf of family members.

---

## 10. User Roles and Use Cases

Duevia is a single-user, offline-first personal productivity application. All features are available to the **Citizen / App User** role:

| Use Case | Actor | Outcome |
| :--- | :--- | :--- |
| **Browse Government Services** | Citizen | Searches or filters services, views eligibility, documents, and steps, and opens the official portal. |
| **Create & Schedule Deadline** | Citizen | Enters title, category, description, date, priority, and notes; saves to SQLite and schedules a 9:00 AM reminder. |
| **Monitor Home Dashboard** | Citizen | Reviews live `Due Today`, `Overdue`, `Upcoming`, and `Completed` counts and all saved deadlines. |
| **Search, Filter, Edit & Delete** | Citizen | Filters deadlines by status/category/keyword, edits fields, toggles completion, or deletes with confirmation. |
| **Receive & Act on Reminders** | Citizen | Sees an in-app popup when Duevia is open on the due date or taps a background notification to open the deadline; marks items completed in Notifications. |
| **Manage Profile & Preferences** | Citizen | Edits display name/note, toggles reminder scheduling, switches Light/Dark theme, shares a text summary, or reads Help & About. |

---

## 11. Useful UI Layouts

Every screen in Duevia uses Material Design 3 components, shared dimension/color/typography tokens, and reusable XML includes (`view_toolbar.xml`, `view_summary_card.xml`, `view_due_item_card.xml`, `view_section_header.xml`, `view_empty_state.xml`, `view_gov_service_card.xml`, `view_notification_card.xml`).

> **Note:** No binary screenshot image files (`.png`/`.jpg`) are currently stored in this repository. The table below documents each implemented screen and its exact XML layout file.

| Screen | Layout File | Key UI Components |
| :--- | :--- | :--- |
| **Main Host & Bottom Nav** | `app/src/main/res/layout/activity_main.xml` | Shared `view_toolbar`, `fragment_container`, `fab_add_due`, and 5-item `BottomNavigationView`. |
| **Home Dashboard** | `app/src/main/res/layout/fragment_home.xml` | Welcome header, `view_summary_card`, 3 stat cards, 4 quick-action cards, `LinearProgressIndicator`, grouped deadline cards, and empty state. |
| **Explore Services** | `app/src/main/res/layout/fragment_explore_services.xml` | Clearable search input, 5 category filter chips, `view_gov_service_card` list, empty state, and **Useful References** hero card. |
| **Service Details** | `app/src/main/res/layout/activity_service_detail.xml` | Back toolbar, overview hero card, **Eligibility**, **Required Documents**, **Application Steps**, and **Official Website** CTA card. |
| **Add / Edit Deadline** | `app/src/main/res/layout/activity_add_deadline.xml` | Back toolbar, Title, Category dropdown, Description, `MaterialDatePicker` Date field, Priority `ChipGroup`, Notes, and Save/Update button. |
| **My Deadlines** | `app/src/main/res/layout/fragment_my_deadlines.xml` | Clearable search bar, status filter chips, category filter chips, `LinearProgressIndicator`, grouped deadline cards, and empty state. |
| **Notifications** | `app/src/main/res/layout/fragment_notifications.xml` | `Active Reminders` / `All` chips, `LinearProgressIndicator`, `view_notification_card` list with **Mark Completed / Reopen** buttons, and empty state. |
| **Profile** | `app/src/main/res/layout/fragment_profile.xml` | Editable user hero card, 3 stat cards, **Reminder Notifications** `MaterialSwitch`, **Appearance** selector, **Help & FAQ**, **Share Summary**, **Data & Privacy**, and **About Duevia**. |
| **Help & About** | `app/src/main/res/layout/activity_help_about.xml` | Back toolbar, **App Purpose** hero card, **Usage Instructions** card, and **Useful Reference Information** card. |

---

## 12. Technical Architecture

Duevia follows a clean, modular **Single-Activity + Multi-Fragment** architecture for primary tabs, paired with focused **Detail/Form Activities** (`ServiceDetailActivity`, `AddDeadlineActivity`, `HelpAboutActivity`) and a centralized **Application + Data + Reminder** layer:

```mermaid
flowchart TD
    App["DueviaApplication (Lifecycle, Theme, Prefs, Background Executor)"]
    Main["MainActivity (Toolbar, FAB, BottomNavigationView, Back Stack)"]

    Home["HomeFragment"]
    Explore["ExploreServicesFragment"]
    Deadlines["MyDeadlinesFragment"]
    Notifs["NotificationsFragment"]
    Profile["ProfileFragment"]

    AddEdit["AddDeadlineActivity (Create / Edit)"]
    SvcDetail["ServiceDetailActivity (Guidance & Portal)"]
    HelpAbout["HelpAboutActivity (Purpose & Guide)"]

    DB["DeadlineDatabaseHelper (SQLite: duevia.db)"]
    Sched["DeadlineReminderScheduler (AlarmManager)"]
    Recv["DeadlineReminderReceiver (BroadcastReceiver)"]

    App --> Main
    Main --> Home
    Main --> Explore
    Main --> Deadlines
    Main --> Notifs
    Main --> Profile

    Home --> AddEdit
    Deadlines --> AddEdit
    Notifs --> AddEdit
    Explore --> SvcDetail
    Profile --> HelpAbout

    Home --> DB
    Deadlines --> DB
    Notifs --> DB
    Profile --> DB
    AddEdit --> DB

    AddEdit --> Sched
    Deadlines --> Sched
    Notifs --> Sched
    Profile --> Sched
    Main --> Sched
    Sched --> Recv
    Recv --> App
```

### How Home Dashboard Displays & Updates All Saved Deadlines

1. On `HomeFragment.onViewCreated()` and `onResume()`, `refreshDashboard()` shows `progress_home_loading` and dispatches `dbHelper.getAllDeadlines()` on `DueviaApplication.runInBackground(...)`.
2. Inside `DeadlineDatabaseHelper.getAllDeadlines()`, every non-completed record has its `dueDate` compared against today's normalized start-of-day `Calendar` via `resolveAutomaticStatus(...)`:
   - Before today → `OVERDUE`
   - Equal to today → `DUE_TODAY`
   - After today → `UPCOMING`
   - Already marked `PAID` → remains `PAID` (`Completed`)
3. Any status transition is persisted back to `duevia.db` immediately, and `HomeFragment` updates on the main thread:
   - Hero summary card (`Upcoming` count) and the 3 stat cards (`Due Today`, `Overdue`, `Completed`).
   - `DeadlineCardBinder.renderGroupedSections(...)` renders **all** saved deadlines into `Due Today`, `Overdue`, `Upcoming`, and `Completed` sections, each displaying title, category/description, due date, semantic status badge, and priority badge.

### How Deadline Reminders Work (Foreground vs. Background)

```mermaid
flowchart TD
    Save["Save / Edit / Boot / App Launch"] --> CheckEnabled{"Reminders enabled in SharedPreferences?"}
    CheckEnabled -- "No" --> Cancel["Cancel AlarmManager PendingIntent"]
    CheckEnabled -- "Yes" --> CheckPaid{"Status == PAID?"}
    CheckPaid -- "Yes" --> Cancel
    CheckPaid -- "No" --> Schedule["Schedule 9:00 AM AlarmManager Trigger"]

    Schedule --> Fire["DeadlineReminderReceiver.onReceive()"]
    Fire --> FG{"App in Foreground? (DueviaApplication.isAppInForeground)"}
    FG -- "Yes" --> Popup["Show In-App Material AlertDialog Popup"]
    FG -- "No" --> Notif["Post NotificationCompat Alert with TaskStackBuilder"]

    OpenApp["User Opens App on Due Date"] --> Resume["MainActivity.onResume()"]
    Resume --> DueToday["showDueTodayPopupsIfNeeded()"]
    DueToday --> Popup
```

- **When the App is Open (Foreground):**
  - `DueviaApplication` tracks active `Activity` lifecycle states (`startedActivityCount > 0` and `currentActivityRef`).
  - If an `AlarmManager` broadcast fires while the app is open, or when `MainActivity.onResume()` runs on a deadline's due date (`showDueTodayPopupsIfNeeded`), Duevia displays an in-app `MaterialAlertDialogBuilder` popup with the deadline title, category, due date, priority, description, **View Deadline**, and **Dismiss** buttons (deduplicated per session via `shownSessionReminderIds`).
- **When the App is in the Background:**
  - `DeadlineReminderReceiver` ensures the high-importance `duevia_deadlines_channel` notification channel exists, checks `POST_NOTIFICATIONS` on Android 13+, and posts a `NotificationCompat` alert with `BigTextStyle` details and a `TaskStackBuilder` `PendingIntent` that opens `AddDeadlineActivity` with `MainActivity` preserved on the back stack.
- **After Device Reboot:**
  - `DeadlineReminderReceiver` listens for `android.intent.action.BOOT_COMPLETED` (`RECEIVE_BOOT_COMPLETED` permission) and calls `DeadlineReminderScheduler.scheduleAllActive(...)` to restore active alarms.

---

## 13. Technical Flow

```mermaid
sequenceDiagram
    actor User
    participant Explore as ExploreServicesFragment
    participant Detail as ServiceDetailActivity
    participant Add as AddDeadlineActivity
    participant DB as DeadlineDatabaseHelper (SQLite)
    participant Home as HomeFragment
    participant Alarm as DeadlineReminderScheduler

    User->>Explore: Browse / search government services
    Explore->>Detail: Open selected service
    User->>Detail: Review eligibility, documents, steps, portal
    User->>Add: Tap "+" FAB or Quick Action to add deadline
    User->>Add: Enter title, category, description, date, priority, notes
    Add->>DB: insertDeadline(record) with resolveAutomaticStatus()
    DB-->>Add: Return row ID
    Add->>Alarm: scheduleReminder(record) at 9:00 AM on dueDate
    User->>Home: Return to Home Dashboard
    Home->>DB: getAllDeadlines() (off main thread)
    DB-->>Home: Return synced records (Due Today / Overdue / Upcoming / Completed)
    Home-->>User: Display updated stats & all grouped deadline cards
```

---

## 14. Technologies Used

| Category | Technology / Version | Purpose |
| :--- | :--- | :--- |
| **Language** | Java (Java 11 compatibility) | Core application logic, Activities, Fragments, SQLite helper, and tests |
| **UI Toolkit** | Android XML + Material Components (`1.12.0`) | Material 3 themes, cards, chips, toolbars, progress indicators, `MaterialDatePicker`, `MaterialSwitch` |
| **AndroidX** | `appcompat:1.7.0`, `activity:1.9.0`, `constraintlayout:2.2.0` | Edge-to-edge UI, `ActivityResultLauncher`, `OnBackPressedCallback`, `TaskStackBuilder`, `ViewCompat` |
| **Local Database** | Android `SQLiteOpenHelper` (`duevia.db`) | Persistent storage for deadline records (`insert`, `query`, `update`, `delete`) |
| **Preferences** | Android `SharedPreferences` (`duevia_prefs`) | User display name/email, reminder toggle, and Light/Dark/System theme mode |
| **Scheduling & Alerts** | `AlarmManager`, `BroadcastReceiver`, `NotificationCompat` | Date-based `9:00 AM` reminders, foreground popups, background notifications, and `BOOT_COMPLETED` restore |
| **Build System** | Gradle `9.5.0` + Android Gradle Plugin `9.3.1` | Version Catalog (`libs.versions.toml`), debug/release builds, APK signing |
| **Testing** | JUnit `4.13.2`, AndroidX Test JUnit `1.2.1`, Espresso `3.6.1`, Android Lint | Unit tests, instrumented SQLite tests, and static code/layout analysis |

---

## 15. Project Folder Structure

```text
Duevia/
├── .gitignore
├── README.md
├── build.gradle
├── settings.gradle
├── gradle.properties
├── gradlew
├── gradlew.bat
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/
│       ├── gradle-wrapper.jar
│       └── gradle-wrapper.properties
└── app/
    ├── build.gradle
    ├── proguard-rules.pro
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml
        │   ├── java/com/duevia/app/
        │   │   ├── AddDeadlineActivity.java
        │   │   ├── DueviaApplication.java
        │   │   ├── HelpAboutActivity.java
        │   │   ├── MainActivity.java
        │   │   ├── ServiceDetailActivity.java
        │   │   ├── data/
        │   │   │   └── DeadlineDatabaseHelper.java
        │   │   ├── model/
        │   │   │   ├── DeadlineRecord.java
        │   │   │   ├── DueItem.java
        │   │   │   └── GovService.java
        │   │   ├── reminder/
        │   │   │   ├── DeadlineReminderReceiver.java
        │   │   │   └── DeadlineReminderScheduler.java
        │   │   └── ui/
        │   │       ├── DeadlineCardBinder.java
        │   │       ├── ExploreServicesFragment.java
        │   │       ├── HomeFragment.java
        │   │       ├── MyDeadlinesFragment.java
        │   │       ├── NotificationsFragment.java
        │   │       └── ProfileFragment.java
        │   └── res/
        │       ├── drawable/          (bg_icon_container, bg_status_pill, vector icons)
        │       ├── layout/            (activity_*.xml, fragment_*.xml, view_*.xml)
        │       ├── menu/              (menu_bottom_nav.xml)
        │       ├── mipmap-anydpi-v26/ (ic_launcher.xml, ic_launcher_round.xml)
        │       ├── values/            (colors.xml, dimens.xml, strings.xml, styles.xml, themes.xml, typography.xml)
        │       ├── values-night/      (themes.xml)
        │       └── xml/               (backup_rules.xml, data_extraction_rules.xml)
        ├── test/java/com/duevia/app/
        │   ├── DeadlineCalculationTest.java
        │   └── ExampleUnitTest.java
        └── androidTest/java/com/duevia/app/
            ├── DueviaDatabaseAndNavTest.java
            └── ExampleInstrumentedTest.java
```

---

## 16. Installation and Setup Instructions

1. **Prerequisites:**
   - Android Studio (with Android SDK Platform 36 and Build-Tools 36.0.0)
   - JDK 11+ (tested with JDK 26 and Gradle 9.5.0)
   - Git
2. **Clone the Repository:**
   ```bash
   git clone https://github.com/suwethak30/Mock.git
   cd Mock
   ```
3. **Configure Local SDK Path:**
   - Ensure `local.properties` in the project root points to your Android SDK, for example:
     ```properties
     sdk.dir=C\:\\Users\\<your-user>\\AppData\\Local\\Android\\Sdk
     ```
4. **Optional Release Signing Setup:**
   - To sign release builds with your own keystore, create `keystore.properties` (gitignored) in the project root:
     ```properties
     storeFile=../duevia-release.jks
     storePassword=<store-password>
     keyAlias=<key-alias>
     keyPassword=<key-password>
     ```
   - If `keystore.properties` is omitted, `app/build.gradle` falls back to `signingConfigs.debug` so `assembleRelease` still builds cleanly.

---

## 17. How to Run the Application

1. Open the cloned repository folder in **Android Studio** and allow Gradle sync to complete.
2. Connect an Android phone (with **USB Debugging** enabled) or start an Android Emulator (API 24+).
3. Click **Run** (`app`), or run via CLI:
   ```powershell
   .\gradlew.bat installDebug --no-daemon
   ```

---

## 18. APK Build and Installation Instructions

1. **Build the Signed Release APK:**
   ```powershell
   .\gradlew.bat assembleRelease --no-daemon
   ```
2. **Locate / Rename the APK:**
   - Gradle outputs the signed APK at:
     `app/build/outputs/apk/release/app-release.apk`
   - Copy or rename it to `Duevia.apk` for distribution if desired.
3. **Verify APK Signature:**
   ```powershell
   apksigner verify --print-certs app/build/outputs/apk/release/app-release.apk
   ```
4. **Install on an Android Device:**
   - Via ADB:
     ```powershell
     adb install -r app/build/outputs/apk/release/app-release.apk
     ```
   - Or transfer `Duevia.apk` to your Android phone and open it to install (grant **Install unknown apps** if prompted).

---

## 19. Testing and Validation

| Check | Command | Scope & Verified Result |
| :--- | :--- | :--- |
| **JVM Unit Tests** | `.\gradlew.bat testDebugUnitTest --no-daemon` | `DeadlineCalculationTest` (`6/6` passed: `DUE_TODAY`, `OVERDUE`, `UPCOMING`, `PAID` status rules, blank/invalid date handling, `9:00 AM` trigger math, chronological ordering, `GovService` / `DeadlineRecord` models) and `ExampleUnitTest` (`1/1` passed). |
| **Instrumented Test APK** | `.\gradlew.bat assembleDebugAndroidTest --no-daemon` | Compiles `DueviaDatabaseAndNavTest` (SQLite CRUD, `DUE_TODAY` status sync, `SharedPreferences` reminder toggle, `AlarmManager` scheduling/cancellation) and `ExampleInstrumentedTest`. *(Execution requires a connected Android device/emulator.)* |
| **Android Lint** | `.\gradlew.bat lintDebug --no-daemon` | Verified zero crash-risk or manifest errors across Java, XML layouts, and resources. |
| **Release Build & Signature** | `.\gradlew.bat assembleRelease --no-daemon` + `apksigner verify` | `lintVitalRelease` and release packaging passed; `app-release.apk` verified with `CN=Duevia` RSA certificate. |

---

## 20. Future Enhancements

- Customizable reminder lead times (e.g., 1 day, 3 days, or 1 week before the due date) and custom alert hours.
- Recurring deadline auto-generation (monthly utilities, annual tax/insurance renewals) upon marking an item completed.
- Encrypted local backup/restore (JSON/CSV export & import) for migrating deadlines between devices.
- Optional attachment support for storing payment receipts and PDFs alongside each deadline.

---

## 21. Project Benefits

- **All-in-One Citizen Utility:** Eliminates switching between scattered government websites and generic reminder apps.
- **Zero-Dependency Offline Privacy:** All deadlines, notes, and user preferences stay locally on-device in SQLite and `SharedPreferences`.
- **Automatic Accuracy:** Eliminates manual status updates by dynamically classifying deadlines into **Due Today**, **Overdue**, **Upcoming**, and **Completed**.
- **Consistent Material 3 Experience:** Unified light/dark theming, accessible `48dp` touch targets, and non-blocking async loading keep the app fast and easy to use.

---

## 22. Conclusion

**Duevia** delivers a complete, native Java/XML Android solution for discovering government service requirements and never missing a critical deadline. With persistent SQLite storage, automatic status synchronization, dual-mode foreground/background `AlarmManager` reminders, comprehensive validation, and a verified signed release APK, the application is ready for installation and everyday use on Android devices (API 24+).
