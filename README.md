# NaijaHush

**Silent Nigerian Call Shield** — an open-source, strictly offline Android app that silently blocks unwanted Nigerian spam calls and keeps your phone peaceful.

Created by **[Dronebug Technologies & Services](https://www.dronebugtech.shop)**
*Precision systems with simplified workflows.*

[![License: MIT](https://img.shields.io/badge/License-MIT-006B3F.svg)](LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android%20(API%2024%2B)-07301E.svg)](https://developer.android.com)
[![Offline](https://img.shields.io/badge/Network-100%25%20Offline-10B981.svg)](#offline-first-privacy)

---

## Key Features

- **100% Offline Protection**: Declares **no `INTERNET` permission** (and explicitly removes any transitive `INTERNET` declaration via manifest merge rules). Zero cloud calls, zero telemetry, zero trackers.
- **Pre-Loaded Nigerian Spam Filters**: Automatically seeds and enforces all four default blocking patterns with instant cross-format matching (`+234`, `234`, `00234`, and local `0` prefixes):
  - `+23420` (starts with)
  - `+234700123` (starts with)
  - `020xxxxxxxx` (exact 11-digit pattern, where each `x` is `0–9`)
  - `0700123xxxx` (exact 11-digit pattern, where each `x` is `0–9`)
- **Silent Rejection**: Uses Android's native `CallScreeningService` (`RoleManager.ROLE_CALL_SCREENING`) to send matched callers straight to voicemail or busy tone with no ringing, popups, or alerts—leaving the entry quietly as a missed call in the dialer.
- **Custom Blocked Numbers**: Add, edit, toggle, delete, search, and check exact numbers, prefixes, or `x` patterns at any time. Changes take effect immediately on the next incoming call.
- **Quick Number Pickers**: Add numbers instantly via the zero-permission Android **Contacts** picker, **Call Log** shortcut, or clipboard **Paste**.
- **Unknown Caller Log**: Records incoming private/unknown calls offline when the mobile network includes any number or display name metadata alongside date and time. Displays `"No hidden numbers revealed yet."` until such a call is recorded.
- **Two-Stage Splash Experience**:
  1. **Brand Splash**: NaijaHush shield logo with Nigerian network wave motifs and Dronebug Technologies & Services attribution.
  2. **Community Splash (6 seconds)**: Diverse smiling Nigerians holding smartphones (screens hidden), top-left NaijaHush logo/slogan lockup, and *"Dem dey mix am"* footer caption.
- **Everyday Language UI**: Clean Material 3 interface free of technical database jargon.

---

## Offline-First Privacy & Honest Platform Notes

1. **Zero Network Access**: All block rules and unknown caller entries stay strictly inside the app's on-device Room storage.
2. **Play Creator Program-Compliant Permissions**:
   - Uses `CallScreeningService` + `ROLE_CALL_SCREENING` instead of prohibited `READ_CALL_LOG`, `WRITE_CALL_LOG`, or `PROCESS_OUTGOING_CALLS` permissions.
   - Uses the zero-permission Android **Contacts Picker** (`Intent.ACTION_PICK`) instead of `READ_CONTACTS`.
   - Does **not** declare `RECEIVE_SMS`, `READ_SMS`, `WRITE_SMS`, or `SEND_SMS`. Users can copy their blocked list in one tap and paste it into their default Messages app's spam filter.
3. **Hidden / Private Caller IDs**: When a caller intentionally hides their number using carrier-level privacy (CLIR / `#31#`), the mobile network strips the phone number before the call reaches the device. No offline Android app can invent or recover a number the carrier withheld. NaijaHush never fakes or guesses caller IDs—if a network still supplies a number or caller name behind a restricted presentation, NaijaHush logs it genuinely with the date and time.

---

## Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose + Material Design 3 (edge-to-edge, adaptive `NavigationBar` / `NavigationRail`)
- **Typography**: Locally bundled Google Fonts (`Space Grotesk`, `Plus Jakarta Sans`, `JetBrains Mono`)
- **Persistence**: Room (KSP) with explicit schema migration (`MIGRATION_1_2`)
- **Media**: Coil Compose for local drawable loading
- **Call Screening**: Android `CallScreeningService` & `RoleManager`

---

## Project Structure

```text
app/src/main/java/com/example/
├── NaijaHushApp.kt                    # Application container exposing local repositories
├── MainActivity.kt                    # Two-stage splash, adaptive navigation, role launcher
├── data/
│   ├── AppDatabase.kt                 # Room database (v2) with default seeding & migration
│   ├── BlockRule.kt                   # Block rule entity & RuleType enum
│   ├── BlockRuleDao.kt                # Reactive Flow & direct screening queries
│   ├── BlockRuleRepository.kt         # Repository layer for block rules
│   ├── DefaultRules.kt                # Pre-loaded Nigerian blocking rules
│   ├── SpamRuleMatcher.kt             # O(N) cross-format (+234 / 0) rule matcher
│   ├── UnknownCallerLog.kt            # Entity for private/unknown incoming call entries
│   ├── UnknownCallerLogDao.kt         # DAO for unknown caller log
│   └── UnknownCallerLogRepository.kt  # Repository for unknown caller log
├── service/
│   └── NaijaHushCallScreeningService.kt # Silent offline incoming call screener
└── ui/
    ├── MainViewModel.kt               # StateFlow ViewModel & UI event bus
    ├── components/                    # Reusable logo, accent bar, rule cards & sheets
    ├── screens/                       # Splash, Shield, Rules, Unknown Caller Log & About
    └── theme/                         # Nigerian Emerald & Obsidian Material 3 theme
```

---

## Building & Testing Locally

### Prerequisites
- Android Studio (latest stable) with JDK 11+
- Android SDK (API 24 minimum, API 37 target)

### Commands
```bash
# Run unit tests (verifies all Nigerian prefix, wildcard, and cross-format rules)
./gradlew :app:testDebugUnitTest

# Build debug APK
./gradlew :app:assembleDebug
```

No API keys, cloud accounts, or `.env` configuration are required.

---

## Contributing

Contributions are welcome! Please see [CONTRIBUTING.md](CONTRIBUTING.md) before opening a pull request.

## License

This project is open source and licensed under the [MIT License](LICENSE).

---

**Dronebug Technologies & Services**
*Precision systems with simplified workflows*
Website: [https://www.dronebugtech.shop](https://www.dronebugtech.shop)
