# LittleCall — Safe Kids Photo Dialer

A native Android app built with **Kotlin** and **Jetpack Compose** designed for 2-to-4-year-old children. Parents configure a small list of trusted contacts so kids can tap a familiar face to call without ever seeing a number keypad or standard dialer.

## Key Features

- **Kid-Safe Main Screen**:
  - Zero number keypads or standard dialers anywhere on the main screen.
  - Full-width, edge-to-edge horizontal contact bars with a large circular photo (or colorful fallback avatar), big bold name, and a large green phone icon.
  - Compact top bar with a top-left `⋮` Parent Menu button, **"Tap to Call"** title, and a live **"X / Y Safe"** badge.
- **Accidental-Tap Protection**:
  - Tapping a contact opens a full-screen **amber countdown screen** (`Calling in 3... 2... 1...`) with their large photo, a big red **CANCEL** button, and spoken **TextToSpeech** feedback (`"Calling Mom"`).
  - If not canceled before 0, the screen turns **green** and places the call using `ACTION_CALL` (with `CALL_PHONE` runtime permission, automatically falling back to `ACTION_DIAL` if denied).
- **Protected Parent Menu**:
  - Tapping the top-left `⋮` opens a **"Parents Only"** math lock modal with a randomized addition question.
  - Pick contacts directly from the Android phone address book (`READ_CONTACTS`) or add manually with a gallery photo picker.
  - Edit contacts, reorder with Up/Down buttons, remove contacts, adjust the contact limit (2–6, default 6), toggle voice readout on/off, and perform a two-step reset.
  - All contacts, photos, and settings persist locally using **DataStore Preferences** and internal app storage.

## Tech Stack

- Kotlin + Jetpack Compose (Material 3)
- AndroidX DataStore Preferences + Kotlinx Serialization
- Coil (`coil-compose`) for contact photo rendering
- Android `TextToSpeech` & `ContactsContract`
- Offline animated characters built with **Lottie Compose** (`lottie-compose:6.7.1`) — 12 dynamically recolored characters powered by 5 custom Bodymovin rigs (`res/raw/lottie_char_*.json`) with idle + delight/calling frame segments

## Building & Running

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```
