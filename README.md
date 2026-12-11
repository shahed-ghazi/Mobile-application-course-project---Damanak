# Damanak (ضمانك) — Receipt & Warranty Keeper

An Arabic-first Android app that keeps your warranties in one place and warns you before they expire.

**CSC 402 — Mobile Application Programming · Term Project · Group 4**
Imam Abdulrahman Bin Faisal University

---

## The problem

Warranties are proven by paper receipts. Thermal receipts fade within months, receipts get scattered across drawers, wallets and photo galleries, and nothing warns the owner that coverage is about to end. A repair that should have been free becomes a paid one.

## The solution

Damanak keeps every warranty on the phone: product, store, purchase date and warranty length. It works out each warranty's expiry date, shows its status at a glance, lists the most urgent first, and keeps reminders and a service history for every product. Each user signs in to a local account, and all data stays on the device.

---

## Features

### In this build (v1.0)

| Feature | Screen(s) |
| --- | --- |
| Local accounts: sign up, sign in, password reset | Sign in, Sign up, Password reset |
| Add a warranty: product, store, purchase date, warranty length (1, 2 or 3 years, or custom), reminder toggle | Add warranty |
| Automatic status for every warranty: Active, Expiring soon (30 days or fewer), Expired | Home |
| Home list sorted by urgency, with summary counts and an empty state | Home |
| Search by name or store, filter by status, change the sort | Search |
| Warranty details, editing in a dialog, and delete confirmation | Warranty details |
| Service history per product (add and view visits) | Maintenance log |
| Preventive care schedule (every 3 or 6 months) with the next reminder date | Care schedule |
| Ownership transfer: generates a transfer code and link for the new owner | Ownership transfer |
| In-app notifications list from saved reminders | Notifications |
| Profile, edit profile and log out | Profile, Edit profile |
| Arabic right-to-left interface with the Cairo font | All |

### Not in this build

| Feature | Status |
| --- | --- |
| Taking or uploading a photo of the receipt | Field shown on the form; capture not implemented yet |
| System push notifications before expiry | Reminders are saved and shown in-app; no background scheduling yet |
| A real scannable QR image for ownership transfer | Code and link are generated; the QR image is a placeholder |
| Cloud sync and backup (Firebase) | Planned in the M2 design; not implemented |
| Reading receipt text automatically (OCR) | Future work |

---

## Screenshots

| Onboarding | Home | Add warranty | Warranty details |
| --- | --- | --- | --- |
| ![Onboarding](docs/screenshots/onboarding.png) | ![Home](docs/screenshots/home.png) | ![Add warranty](docs/screenshots/add-warranty.png) | ![Warranty details](docs/screenshots/details.png) |

| Search | Care schedule | Ownership transfer | Profile |
| --- | --- | --- | --- |
| ![Search](docs/screenshots/search.png) | ![Care schedule](docs/screenshots/care.png) | ![Ownership transfer](docs/screenshots/transfer.png) | ![Profile](docs/screenshots/profile.png) |

---

## Tech stack

| Area | What we used |
| --- | --- |
| Language | Kotlin |
| UI | Jetpack Compose, Material 3, Cairo font, Arabic RTL |
| Architecture | MVVM with unidirectional data flow |
| State | ViewModel + StateFlow (one UiState per screen) |
| Navigation | Navigation Compose: one `AppNavHost`, 15 routes in `Routes.kt` |
| Local database | Room 2.8 with KSP (8 tables) |
| Session | `SessionManager` (SharedPreferences) and `PasswordHasher` (SHA-256) |
| Dates | `java.time` with core library desugaring |

**Minimum SDK:** 24 · **Target SDK:** 37 · **Application ID:** `com.damanak.app`

---

## Architecture

```
Compose Screen  ──events──▶  ViewModel  ──calls──▶  Repository  ──▶  Room DAO  ──▶  SQLite
      ▲                          │
      └──────── UiState (StateFlow) ◀── Flow ◀──────────────────────────┘
```

- **Screens** are split into a **Route** (gets the ViewModel and handles navigation) and a **stateless Screen** (draws plain values), so every screen can be previewed on its own.
- **ViewModels** hold one `UiState` per screen as a `StateFlow` and call repositories in `viewModelScope`.
- **Repositories** wrap the Room DAOs; Room is the single source of truth, so the app works without internet.
- **Room tables (8):** User, Store, Warranty, Receipt, ServiceVisit, MaintenanceTask, OwnershipTransfer, Reminder. Warranty is the centre: deleting a warranty also deletes its receipts, visits, tasks, transfers and reminders.
- **Navigation:** Splash → Onboarding → Sign in / Sign up → Home. Home, Search, Notifications and Profile share one bottom bar. Warranty details opens Maintenance log, Ownership transfer and Care schedule, each receiving the product id as a route argument (for example `detail/{productId}`).

The M2 design also planned a separate domain layer and Firebase sync; the final build goes straight from ViewModel to Repository and keeps all data local. Full design documents: [Architecture](docs/architecture.md) · [Architecture diagram](docs/architecture.png) · [Navigation map](docs/navigation-map.png) · [Database design](docs/database/).

---

## Project structure

```
app/src/main/java/com/damanak/app/
├── MainActivity.kt
├── data/
│   ├── local/
│   │   ├── DamanakDatabase.kt
│   │   ├── dao/          # one DAO per table
│   │   └── entity/       # Room entities and enums
│   ├── repository/       # one repository per table
│   └── session/          # SessionManager, PasswordHasher
└── ui/
    ├── navigation/       # Routes, AppNavHost
    ├── theme/            # colours, type, spacing tokens
    ├── components/       # shared header, bottom bar, loading state
    ├── splash/  onboarding/  auth/
    ├── home/  search/  addedit/  detail/  maintenance/
    ├── care/  transfer/  notifications/  profile/
```

---

## Getting started

1. Clone the repository:
   ```bash
   git clone https://github.com/shahed-ghazi/Mobile-application-course-project---Damanak.git
   ```
2. Open the folder in a recent stable version of Android Studio (the project uses Android Gradle Plugin 9.4 and Kotlin 2.2).
3. Wait for Gradle sync to finish.
4. Run the `app` configuration on an emulator or a device with Android 7.0 (API 24) or newer.
5. On first launch, go through Onboarding and create an account with **Sign up**.

## Running the tests

```bash
./gradlew test                  # unit tests (app/src/test)
./gradlew connectedAndroidTest  # instrumented tests (needs a running emulator or device)
```

`RoutesTest` checks every route constant and the helper functions that build routes with a product id.

---

## Team

| Member | Role and main work |
| --- | --- |
| Shahed Al-Harbi | Team lead · repository and issues · project foundation (theme, navigation, shared components) · Splash, Onboarding, session · Care schedule and Ownership transfer · MaintenanceTask and OwnershipTransfer tables |
| Fatimah Almassari | Sign in, Sign up and Password reset · local accounts · User table · style guide and navigation map |
| Shahad Al-Dossary | Home and warranty status logic · Search and filter · Warranty table · architecture section (M2) |
| Munira Almugrin | Add warranty · Store and Receipt tables |
| Rahaf Alghamdi | Warranty details and delete · Maintenance log · ServiceVisit table |
| Sarah Al-Jabran | Profile, Edit profile and Notifications · Reminder table · database documentation (sections 4 and 6) |

Full breakdown with commits and pull requests: [Contribution summary](docs/CONTRIBUTIONS.md).

---

## AI use

AI tools were used as development aids and every use is logged in the [AI Use Log](AI_USE_LOG.md). In short:

- **Gemini** (including the Android Studio agent): navigation map tool choice, language review, Figma ideas, Search screen, Home and Search connection to Room, Warranty and ServiceVisit tables, maintenance log and details screens.
- **ChatGPT:** library list, README and GitHub guidance, Receipt table, Add warranty connection to Room.
- **Claude:** architecture diagram and key classes, Android Studio agent prompts, Profile, Edit profile and Notifications support, database diagram and documentation tidy-up.

Every output was reviewed, built and tested on the emulator before merging, and each member can explain the code in her own screens.

---

## Documentation

| Milestone | File |
| --- | --- |
| M1 | Project proposal |
| M2 | [Architecture](docs/architecture.md) · [Architecture diagram](docs/architecture.png) · [Navigation map](docs/navigation-map.png) · [Style guide](docs/style-guide.md) · [Wireframes](docs/wireframes/) · [Figma prototype](docs/figma.md) |
| M3-A | [Database design](docs/database/) |
| Final | [Contribution summary](docs/CONTRIBUTIONS.md) · [Presentation](docs/presentation/) · Demo video: [link](docs/presentation/Damanak%20Final%20Demo.mp4) |
| All | [AI Use Log](AI_USE_LOG.md) |

---

## Working practices

- One branch and one pull request per screen or table (for example `phase2/fatimah-auth`, `room/munira-receipt`)
- Pull requests are reviewed before merging into `main`
- AI use is logged in `AI_USE_LOG.md` in the same pull request

## License

Coursework submission for CSC 402. Not licensed for reuse.
