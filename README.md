# TUSMindSpace

A simple mindfulness and wellbeing app for TUS students, built with Kotlin and Jetpack Compose
for Android (TUS, Advanced Mobile App Development – individual project).

Students can check in with their mood, keep a private journal, follow short meditations with a
breathing guide, keep a daily streak, get a gentle daily reminder, find wellbeing resources on
their campus map, and quickly contact Student Support. Everything is stored on the phone first,
with optional cloud backup.

## Features

| Brief requirement | How TUSMindSpace meets it |
|---|---|
| **Local database (Room)** | Moods, journal entries, meditation sessions and settings are saved in a Room database (`data/`). Screens read from Room through Flows, so they update automatically. |
| **Firebase** | Optional cloud backup: anonymous Firebase Authentication, and Firestore copies of moods, journal entries and sessions (uploaded after each save, plus a **Sync now** button in Settings). |
| **Daily notification** | A daily reminder at a time the user picks, scheduled with WorkManager, plus a "Send test reminder" button. Tapping the notification opens the app. |
| **Google Maps** | The Resources tab shows a map of the selected campus with green (service) and blue (event) markers; each resource has a detail screen with a small map and a "Get directions" button. |
| **Contact Us** | A Contact Us screen with Call Student Support, Emergency 112 (both open the dialler, no phone permission needed) and Email buttons. Linked from Home, Resources and Settings. |
| **Navigation** | Five tabs (Home, Meditate, Journal, Resources, Settings) with Compose Navigation, plus detail screens (journal editor, meditation session, session complete, resource details, contact). |
| **Phone and tablet** | Bottom bar on phones, side rail on tablets and in landscape; content limited to 720dp wide; Home shows two columns on wide screens; the session screen re-arranges in landscape. |

Other features: mood-based meditation suggestion, meditation timer with an animated breathing
circle, journal search, streak and minutes-this-week progress.

## Architecture

The app is deliberately simple:

```
Screen (Jetpack Compose)  →  ViewModel  →  Room DAO  →  Room database (source of truth)
                                  │
                                  └──→  CloudSync  →  Firebase Auth + Firestore (optional copy)
```

- **Screens** (`ui/screens/`) only draw the UI and pass taps to their ViewModel.
- **ViewModels** (`AndroidViewModel`) hold screen state and get the database from
  `MindSpaceApplication`, which creates it once. No dependency-injection library is used.
- **Room** (`data/`) is the source of truth. Every row has a UUID string id, so the same row has
  the same id in Firestore.
- **CloudSync** (`sync/CloudSync.kt`) copies rows to Firestore after they're saved in Room and
  does the two-way "Sync now". If Firebase isn't set up it does nothing.
- **Notifications** (`notifications/`) contain the notification channel, the reminder
  notification and the WorkManager `ReminderWorker`.
- Fixed content (meditations, affirmations, campuses, resources, contact details) is in
  `data/Content.kt`.

## Building the app

### Requirements
- Android Studio Quail (AGP 9.3, Gradle 9.5, Kotlin 2.4)
- JDK 17
- An emulator or device with Android 8.0 (API 26) or newer

Open the `TUSMindSpace` folder in Android Studio and press **Run**, or from a terminal:

```
./gradlew assembleDebug      # build app/build/outputs/apk/debug/app-debug.apk
./gradlew installDebug       # install on the running emulator
```

### Optional: Firebase (cloud backup)
The app builds and runs **without** Firebase; Settings then shows "Cloud backup: Not configured".
To turn it on:
1. Create a Firebase project and add an Android app with package name `ie.tus.mindspace`.
2. Download `google-services.json` and put it in the `app/` folder (it is git-ignored).
3. In the Firebase console, enable **Authentication → Anonymous** and create a **Firestore** database.
4. Publish the rules in `firestore.rules` (Firestore → Rules), so each user can only read and
   write their own `users/{uid}` data.

### Optional: Google Maps
The app builds and runs **without** a Maps key; the Resources screens then show
"Map unavailable – see README". To turn the map on:
1. Create an API key with the **Maps SDK for Android** enabled in Google Cloud Console.
2. Add it to `local.properties` in the project root (this file is git-ignored):
   ```
   MAPS_API_KEY=your_key_here
   ```
3. Rebuild. Gradle passes the key into the manifest and `BuildConfig`.

### Placeholders to replace
The TUS Student Support phone, hours and email (`SupportContacts` in `data/Content.kt`), the campus
coordinates and the example resources are clearly marked `TODO` placeholders and must be replaced
with real details from TUS.

## Running the tests

```
./gradlew test                   # unit tests (StreakTest) – run on the computer
./gradlew connectedAndroidTest   # instrumented test (JournalDaoTest) – needs a running emulator
```

`connectedAndroidTest` uninstalls the app when it finishes; run `./gradlew installDebug` again
afterwards.

## Screenshots

| Home | Meditate | Session |
|---|---|---|
| _screenshot coming soon_ | _screenshot coming soon_ | _screenshot coming soon_ |

| Journal | Resources (map) | Settings |
|---|---|---|
| _screenshot coming soon_ | _screenshot coming soon_ | _screenshot coming soon_ |

| Tablet / landscape |
|---|
| _screenshot coming soon_ |
