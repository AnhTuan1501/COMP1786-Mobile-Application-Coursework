# COMP1786 Coursework 1 – Conference Platform

Two mobile apps that share one Firebase Realtime Database:

| Folder | App | Technology | Features |
|---|---|---|---|
| `AdminApp/` | **Conference Admin** – organisers create and manage events and sessions | Native Android, Java + XML, SQLite | a) – f) |
| `UserApp/` | **Conference Events** – attendees browse, search and favourite events | .NET MAUI (C# + XAML), Android target | g), h) + creative features |

```
Admin app ──► local SQLite ──► upload / sync ──► Firebase Realtime Database ──► User app
                                                                              └─ local SQLite (favourites only)
```

---

## 1. Requirements

| Tool | Version used |
|---|---|
| Android Studio (with Android SDK Platform 34 and Build-Tools 34) | Android Studio + bundled JBR (Java 21) |
| JDK | 17 or newer (the one bundled with Android Studio is fine) |
| Visual Studio with the **.NET Multi-platform App UI development** workload (includes Android) | Visual Studio 18 / .NET SDK 11 |
| Android emulator or phone | Tested on an API 36 emulator (Pixel, 320×640) |
| Internet connection | Needed for upload (admin) and for loading events (user) |

---

## 2. Running the Admin app (`AdminApp/`)

**Android Studio:** *File → Open* → select the `AdminApp` folder → wait for Gradle sync → pick an emulator → **Run**.
(If Android Studio asks for the SDK location it creates `local.properties` automatically.)

**Command line (Windows):**
```
cd AdminApp
gradlew.bat assembleDebug testDebugUnitTest
adb install -r app\build\outputs\apk\debug\app-debug.apk
```
Package name: `com.coursework.conferenceadmin`. Build settings: Gradle 8.7, AGP 8.5.2, compileSdk 34, minSdk 24.

## 3. Running the User app (`UserApp/`)

**Visual Studio:** open `UserApp/UserApp.csproj` → choose an Android emulator as the target → **Run**.

**Command line:**
```
cd UserApp
dotnet build -f net11.0-android -c Debug
adb install -r bin\Debug\net11.0-android\com.coursework.conferenceuser-Signed.apk
```
Package name: `com.coursework.conferenceuser`. The APK contains all .NET assemblies (`EmbedAssembliesIntoApk`), so it can be installed on its own.

**Suggested order for a demo:** open the Admin app → create events and sessions → tap **Upload to cloud** (cloud icon) → open the User app.

---

## 4. Firebase setup

- Firebase project: `event-management-6d467`, Realtime Database in `asia-southeast1`.
- Admin app config: `AdminApp/app/google-services.json` (read by the google-services Gradle plugin).
- User app: reads the database with plain HTTPS GET requests (REST API). The URL is the `DatabaseUrl` constant in `UserApp/Services/FirebaseService.cs`.
- **Security:**
  1. Firebase console → *Authentication* → *Sign-in method* → enable **Anonymous**. The admin app signs in anonymously before each upload.
  2. Firebase console → *Realtime Database* → *Rules* → paste `database.rules.json` (in this folder) → **Publish**.
     The rules work like this:
     - Anyone can read `events`, `sessions` and `info`. The user app needs no login.
     - Only signed-in clients can write.
     - Every record is validated: key format (`E-0001`, `S-0001`), required fields, date `dd/MM/yyyy`, time `HH:mm`, allowed type and status values, and maximum lengths.
     - Everything else is closed.

Cloud data structure:
```
events/E-0001   { id, name, date, location, organiser, type, status, description, contactEmail, contactPhone, sessionCount }
sessions/S-0001 { id, eventId: "E-0001", name, time, speaker, room, type, description }
info/lastUpload  server time of the last upload
```

---

## 5. Features and where they are implemented

Admin app paths are relative to `AdminApp/app/src/main/java/com/coursework/conferenceadmin/`.

| Feature | What it does | Main files |
|---|---|---|
| **a) Event management** | Required fields: name, date, location, organiser, type. Status is chosen from a list and defaults to Upcoming. Optional fields: description, contact email, contact phone. Each required field shows its own inline error. The date is checked as a real `dd/MM/yyyy` date (DatePicker, or typed). Email and phone are validated only if filled in. Duplicate name + date is rejected. A confirmation dialog shows all details with **Edit** / **Confirm**. Material components, themes, styles, resources and a toolbar menu. | `presentation/event/EventFormActivity.java`, `utils/ValidationUtils.java`, `data/database/DatabaseHelper.java` (`isDuplicateEvent`) |
| **b) Sessions** | Add, edit and delete with confirmation. Auto-generated read-only Session ID (`S-0001`). Required: name and time (TimePicker). Type from a Spinner (Workshop, Presentation, Panel Discussion, Networking, Keynote, Others). Optional: speaker, room, description. | `presentation/session/SessionFormActivity.java`, `SessionAdapter.java` |
| **c) Event ↔ sessions** | The event list shows name, date, organiser and number of sessions. Event Details lists the event's sessions sorted by time. Deleting an event deletes its sessions (`ON DELETE CASCADE`, foreign keys on). | `presentation/event/EventListActivity.java`, `EventDetailsActivity.java`, `DatabaseHelper.java` |
| **d) Search** | Events by part of the name or description (live), plus advanced search by date and organiser. Tapping a result opens the details. Sessions within an event can be searched by name or description. | `presentation/search/SearchActivity.java`, `EventDetailsActivity.java` |
| **e) Cloud upload + sync** | Checks the network first (`ConnectivityManager`). Reads SQLite on a background thread and uploads everything in one `updateChildren` call, with a progress dialog and success or error message. Local data is the source of truth: each upload replaces the cloud data, so edits and deletes are synchronised. After the first upload, local changes are synced automatically when back online, and a status bar shows the sync state. | `data/firebase/FirebaseHelper.java`, `utils/NetworkUtils.java`, `utils/SyncStatus.java` |
| **f) Extra features** | **QR code** for each session: show, save to gallery, share. **Schedule export**: a text schedule of an event's sessions in time order, saved as `.txt` and shared. Upload runs in a background thread. | `utils/QrCodeUtils.java`, `utils/ScheduleUtils.java` |
| **g) Hybrid user app** | MAUI Shell with Events / Search / Favourites tabs. Event list from Firebase with pull-to-refresh. Event details with sessions, and session details. Search by name (partial, case-insensitive) and by date. Friendly offline and error messages with a retry option. Light and dark aware styles. | `UserApp/Pages/*`, `UserApp/Services/FirebaseService.cs`, `UserApp/Resources/Styles/*` |
| **h) Favourites** | Add or remove a favourite on Event Details. Stars appear on all lists. A Favourites tab lists them. Stored in local SQLite (sqlite-net), so favourites survive a restart. Events that were deleted, or can't be loaded while offline, are shown faded. | `UserApp/Services/LocalDatabaseService.cs`, `UserApp/Models/FavouriteEvent.cs`, `UserApp/Pages/FavouritesPage.xaml(.cs)` |
| **Creative features in the user app** | **Scan QR**: import a QR image made by the admin app → open that session from Firebase. Invalid images, non-session codes and missing sessions are handled. **Export schedule** from Event Details. | `UserApp/Services/QrService.cs`, `UserApp/Services/ExportService.cs`, `UserApp/Pages/EventsPage.xaml.cs` |

Unit tests (`AdminApp/app/src/test/...`): `ValidationUtilsTest` (date, time, email, phone) and `ScheduleUtilsTest`.
Screenshots of every feature: `AdminApp/screenshots/` (A01…F03) and `UserApp/screenshots/` (G01…H05, F04…F09).

---

## 6. Test data hints

1. In the Admin app add an event, e.g. *Mobile Dev Summit*, 15/03/2027, Greenwich Campus, Dr Smith, Conference.
2. Add 2–3 sessions to it (e.g. 09:00 Keynote, 10:30 Workshop).
3. Tap the cloud icon to upload.
4. In the User app, pull down to refresh.

To test the QR feature:
1. In the Admin app, open a session → **Show QR code** → **Save**.
2. In the User app, tap **Scan QR** → pick `Pictures/ConferenceAdmin/qr_S-xxxx.png`.

---

## 7. Third-party libraries and references

| Library | Used for | Source |
|---|---|---|
| Firebase Realtime Database + Firebase Auth (Android SDK, BoM 33.7.0) | Cloud database, anonymous sign-in | https://firebase.google.com/docs/database/android/start |
| Firebase Realtime Database REST API | Reading data in the user app | https://firebase.google.com/docs/reference/rest/database |
| Material Components for Android 1.11.0 | Cards, text fields, buttons, FAB | https://github.com/material-components/material-components-android |
| ZXing core 3.5.3 | Drawing the session QR code (admin) | https://github.com/zxing/zxing |
| ZXing.Net 0.16.9 | Reading the QR code from an image (user) | https://github.com/micjahn/ZXing.Net |
| sqlite-net-pcl 1.9.172 + SQLitePCLRaw.bundle_green | Local favourites database (user) | https://github.com/praeclarum/sqlite-net |
| .NET MAUI | User app framework | https://learn.microsoft.com/dotnet/maui |

The rest of the code was written for this coursework, based on the module's lecture and lab material.

---

## 8. Known limitations

- The user app imports the QR code from an **image file**; live camera scanning is not implemented.
- Sync is one-way (admin → cloud). Each upload sends the **whole** data set, which is fine for small data; a live system would send only the changes.
- Writes are protected by **anonymous** authentication plus validation rules. Anyone with the admin APK could still sign in anonymously. A live system should use real admin accounts (email/password) and restrict writes to those user IDs.
- The user app is built for Android only; iOS and Windows targets were removed to keep builds fast.
