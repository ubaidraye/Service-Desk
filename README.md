# ServiceDesk — Workshop Service Management App

A comprehensive Android workshop/service desk management application built with **Jetpack Compose**, **Room**, **Hilt**, and **Kotlin**. Track car service workflows from inventory to handover with a Kanban-style board, CSV import/export, backup/restore, and detailed workshop statistics.

## 📱 App Overview

**ServiceDesk** is designed for automotive workshops and service centers to manage vehicle service jobs through a complete lifecycle. Each car moves through a configurable workflow with visual status tracking, customer communication, and detailed analytics.

- **Package**: `com.raye.servicedesk`
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 34
- **Compile SDK**: 37
- **Language**: Kotlin 100%
- **UI**: Jetpack Compose with Material3
- **Architecture**: Clean Architecture (UI → Domain → Data)
- **DI**: Dagger Hilt
- **Database**: Room + DataStore
- **Build**: Gradle Kotlin DSL with R8 minification

---

## 🏗️ Architecture

The project follows **Clean Architecture** with clear separation between layers:

```
app/src/main/java/com/raye/servicedesk/
├── ui/                          # Presentation layer (Jetpack Compose)
│   ├── components/              # Reusable Compose components
│   ├── screen/                  # Top-level screen composables
│   ├── sheets/                  # Bottom sheet dialogs
│   ├── state/                   # UI state models
│   ├── theme/                   # Material3 theming (Color, Shape, Type, Theme)
│   └── viewmodel/               # Hilt ViewModels
├── domain/                      # Business logic layer
│   ├── model/                   # Domain models & enums
│   ├── repository/              # Repository interfaces
│   └── usecase/                 # Business use cases
└── data/                        # Data layer
    ├── local/                   # Room database & DAOs
    ├── mapper/                  # Entity ↔ Domain mapping
    ├── repository/              # Repository implementations
    └── seed/                    # Sample data provider
```

### Layer Responsibilities

| Layer | Responsibility |
|-------|---------------|
| **UI** | Jetpack Compose screens, sheets, components, theming, state observation |
| **ViewModel** | Hilt-injected ViewModels, UI state management, user action handling |
| **Domain** | Business rules, use cases, repository interfaces, domain models |
| **Data** | Room entities/DAOs, DataStore preferences, repository implementations, seed data |

---

## 🎯 Features

### 🚗 Car Management
- **Add cars** with license plate validation (Indian format support: `MH 12 AB 1234` or `22 BH 4521 AA`)
- **Plate normalization** — auto-formats and validates plates with visual badge display
- **Car details** — brand, model, colour, odometer, fuel level, job card number, notes
- **Customer info** — name, phone, driver name/phone (for PnD drivers)
- **Job types** — Paid, Coupon (Free), 3M only, Body shop
- **Customer types** — Walk-in or PnD (Pickup & Delivery) driver
- **Promised delivery time** with late detection

### 🔄 Workflow Management (Kanban Board)
Four board sections track each car's service progress:

| Section | Description |
|---------|-------------|
| **Needs Me** | Cars requiring immediate attention (inventory, job card, customer approval, close job card) |
| **Waiting** | Cars waiting on customer approval, parts, or pickup |
| **Workshop** | Cars actively in the workshop (work in progress) |
| **Done** | Completed cars awaiting accounts copy |

**Workflow Steps** (tracked per car):
1. **Inventory** — car received
2. **Job Card** — estimate signed
3. **FI (Final Inspection)** — work done / 3M work done
4. **Close** — job card closed, invoice attached
5. **Handover** — handed over to customer/driver
6. **Accounts** — copy given to accounts

Each step can be toggled on/off. Moving a car to certain places (e.g., Trial, Fender Wash, Auto Wash, Drying, 3M, Bodyshop, Ready) can auto-tick the FI step.

### ⚡ Additional Work & Customer Messaging
- **Found items** — record additional work discovered during inspection
- **Approval workflow** — Found → Approved → Booked → Available → Declined/ASKED
- **Customer messages** — auto-generated WhatsApp/SMS-ready messages for:
  - Additional work approval requests with estimated cost
  - Job completion notifications with bill amount
  - Work-in-progress updates with promised time

### 📊 Workshop Statistics
Real-time dashboard statistics:

- **Open cars** count by section (Needs Me / Waiting / Workshop)
- **Delivered today** count
- **Late cars** (past promised time, not yet delivered)
- **Customer waiting** active count
- **Pending accounts copies** (delivered but not ticked to accounts)
- **Pending approvals** (additional work found/asked)
- **Pending parts to book** (approved additional work)
- **Awaiting parts** (booked additional work)
- **Average turnaround time** (minutes, for cars delivered today)
- **Total billed today** and **total estimated open**
- **Place occupancy** — cars per workshop place (G, UG, UP, FI, Trial, etc.)
- **Job type breakdown** — Paid, Coupon, 3M, Body shop counts

### 🔍 Search & Filtering
- **Smart search** — search by plate number, customer name, driver name, phone, job card no, model, visit ID
- **Plate-aware search** — typing a plate suggests matching cars or offers to add a new car
- **Filter chips** — visual chips for active filters with one-tap removal
- **Filter categories**:
  - Job Type (Paid, Coupon, 3M, Body)
  - Customer Type (Walk-in, PnD)
  - Workshop Place (G, UG, UP, FI, Trial, Fender, Auto, Dry, 3M, Bodyshop, Ready)
  - Days (Today, Yesterday, Last 7, Last 30)
  - Time Bucket (AM / Midday / PM)
  - Wait time (Over 1h / 3h / 1 day)
  - Late only / Customer waiting only
  - Custom date selection
- **Sort options**: Entry oldest/newest, Longest idle, Next step rank, Promised time, Place, Plate A-Z

### 💾 Data Import / Export

**CSV Import** — Import service records from CSV with automatic column detection:
- Supports columns: Visit ID, Date, Car number, Model, Colour, Service, Customer, Phone, Driver name/phone, Job card no, Time in, Promised, Status, Current place, Inventory/Job card/FI/Delivered done timestamps, Place moves, Estimated/Final INR, Payment mode, Note
- Smart timestamp parsing (flexible formats: `12 Jan 14:30`, `14:30`, `2026-01-12 14:30`)
- Duplicate detection by plate + date
- Optional "only open cars" filtering
- Detailed import summary (added, updated, duplicates, skipped)

**CSV Export** — Export all cars to CSV with full detail including place moves and timestamps.

**JSON Backup / Restore** — Full database backup as JSON with clipboard copy/share support.

### 🎨 Theming & Customization

**Theme Presets** (6 options):
| Preset | Description |
|--------|-------------|
| Signal Red | Motorsport job-control board (default) |
| Cobalt Bay | Crisp Honda workshop precision blue |
| Pitlane Amber | Warm racing ochre contrast |
| Garage Emerald | Calm technical mineral teal |
| Bodyshop Plum | Custom studio violet tones |
| Wallpaper | Matches device colours (dynamic) |

**Theme Modes**: System, Light, Dark

**Card Density**: Showroom (large plate & colour header) or Compact (dense board)

**Other Preferences**: Expressive motion animations, show quick actions on cards, active tab persistence

### 👥 Driver Directory
- Save frequently used PnD driver names and phones
- Auto-populate when adding cars for the same driver
- Quick-select from saved drivers in the intake wizard
- Remove drivers from the directory

---

## 📐 Domain Models

### ServiceCar
The core entity representing a car in service:

| Field | Type | Description |
|-------|------|-------------|
| `id` | String | Unique UUID |
| `visitId` | String | Visit ID (e.g., `2026-01-12-01`) |
| `plate` | String | License plate (normalized) |
| `entryDate` | String | Entry date (YYYY-MM-DD) |
| `timeIn` | Long | Entry timestamp (ms) |
| `type` | JobType | Paid / Coupon / 3M / Body |
| `customerType` | CustomerType | Walk-in / PnD |
| `customerName` | String | Customer name |
| `phone` | String | Customer phone |
| `driverName` / `driverPhone` | String | PnD driver details |
| `isCustomerWaiting` | Boolean | Customer waiting at desk |
| `promisedAt` | Long? | Promised delivery time (ms) |
| `brand` / `model` / `colour` | String | Vehicle details |
| `odometerKm` | Int? | Odometer reading |
| `fuelLevel` | FuelLevel | NONE / E / 1/4 / 1/2 / 3/4 / F |
| `estimatedAmount` / `finalAmount` | Double? | Pricing |
| `paymentMode` | PaymentMode | NONE / UPI / Cash / Card / Insurance |
| `place` | WorkshopPlace? | Current workshop location |
| `additionalWork` | List<AdditionalWork> | Found/additional items |
| `note` | String | Free-text note |
| `steps` | WorkflowSteps | Workflow step timestamps |
| `updatedAt` / `placeChangedAt` | Long | Timestamps |
| `locationHistory` | List<PlaceMove> | Place movement history |
| `isSample` / `isImported` | Boolean | Data origin flags |

### JobType
| Type | Code | Label | Color |
|------|------|-------|-------|
| PAID | `paid` | Paid service | `#2563EB` |
| COUPON | `coupon` | Free coupon | `#16A34A` |
| THREE_M | `3m` | 3M only | `#A16207` |
| BODY | `body` | Body shop | `#7C3AED` |

### WorkshopPlace
| Place | Code | Label | After FI |
|-------|------|-------|----------|
| G | `g` | G | No |
| UG | `ug` | UG | No |
| UP | `up` | UP | No |
| FI | `fi` | FI | No |
| Trial | `trial` | Trial | Yes |
| Fender | `fender` | Fender wash | Yes |
| Auto | `auto` | Auto wash | Yes |
| Dry | `dry` | Drying + polish | Yes |
| 3M | `3m` | 3M | Yes |
| Bodyshop | `bodyshop` | Body shop | No |
| Ready | `ready` | Ready | Yes |

---

## 🛠️ Technical Details

### Build Configuration

**Gradle** (Kotlin DSL):
- Wrapper: Gradle 9.9.4
- Android Gradle Plugin: 9.5.3
- Kotlin: 2.2.10
- Compose BOM: 2026.02.01
- R8 minification: Enabled for release
- Resource shrinking: Enabled for release
- Signing: Release keystore (project root: `release.keystore`)

**Key Dependencies**:
- `androidx.compose.material3` — Material3 UI
- `androidx.room` — Local database
- `androidx.datastore.preferences` — Preferences storage
- `dagger.hilt` — Dependency injection
- `ksp` — Kotlin Symbol Processing (Room + Hilt)
- `kotlinx.serialization.json` — JSON backup/restore
- `kotlinx.coroutines` — Async programming

### Database Schema

**Table**: `service_cars`
- All `ServiceCar` fields stored as columns
- `additionalWork` and `locationHistory` stored as JSON strings
- Workflow step timestamps stored as individual nullable columns
- Auto-migration via Room versioning (current version: 3)

### Plate Validation Regex
- **Standard**: `^[A-Z]{2}\d{1,2}[A-Z]{0,3}\d{1,4}$` (e.g., `MH 12 AB 1234`)
- **BH Series**: `^\d{2}BH\d{4}[A-Z]{1,2}$` (e.g., `22 BH 4521 AA`)

---

## 🚀 Getting Started

### Prerequisites
- Android Studio (latest stable)
- Android SDK 34+
- JDK 11+

### Build & Run

```bash
# Clone the repository
git clone https://github.com/ubaidraye/Service-Desk.git
cd Service-Desk

# Build debug APK
./gradlew :app:assembleDebug

# Build release APK (requires signing config)
./gradlew :app:assembleRelease

# Install debug APK to connected device
./gradlew :app:installDebug

# Run lint checks
./gradlew :app:lintRelease
```

### Release Signing
The release build is configured with a signing config. The keystore (`release.keystore`) and passwords are configured in `gradle.properties`. For CI/CD or team sharing, set these via Gradle properties:

```properties
RELEASE_STORE_PASSWORD=your_store_password
RELEASE_KEY_ALIAS=your_key_alias
RELEASE_KEY_PASSWORD=your_key_password
```

---

## 📂 Project Structure Summary

```
ServiceDesk/
├── app/
│   ├── build.gradle.kts              # App module build config
│   ├── proguard-rules.pro            # R8 keep rules
│   ├── release.keystore              # Release signing keystore
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/raye/servicedesk/
│       │   │   ├── MainActivity.kt
│       │   │   ├── ServiceDeskApp.kt (Hilt Application)
│       │   │   ├── data/             # Data layer
│         │   │   │   ├── local/      # Room DB, DAOs, entities
│         │   │   │   ├── mapper/     # Entity↔Domain mappers
│         │   │   │   ├── repository/ # Room + DataStore impls
│         │   │   │   └── seed/       # Sample car data
│         │   │   ├── domain/         # Domain layer
│         │   │   │   ├── model/      # Domain models & enums
│         │   │   │   ├── repository/ # Repository interfaces
│         │   │   │   └── usecase/    # Business use cases
│         │   │   └── ui/             # UI layer (Compose)
│         │   │       ├── components/ # Reusable UI components
│         │   │       ├── screen/     # Main board screen
│         │   │       ├── sheets/     # Bottom sheets (Add, Detail, Filter, etc.)
│         │   │       ├── state/      # UI state classes
│         │   │       ├── theme/      # Material3 theme
│         │   │       └── viewmodel/  # Hilt ViewModel
│       │   └── res/                  # Resources (values, drawable, mipmap, xml)
├── build.gradle.kts                  # Root build config
├── settings.gradle.kts               # Module settings
├── gradle.properties                 # Gradle & signing properties
├── gradle/
│   ├── wrapper/                      # Gradle wrapper
│   └── libs.versions.toml            # Dependency versions
└── .agents/skills/                   # Antigravity AI skills (Android)
```

---

## 🎨 UI Components

| Component | File | Description |
|-----------|------|-------------|
| **ServiceDeskScreen** | `ui/screen/` | Main Kanban board with 4 tabs (HorizontalPager) |
| **ExpressiveTopBar** | `ui/components/` | App bar with search, stats, filter chips, actions |
| **SwipeableCarCard** | `ui/components/` | Swipeable car card with quick actions |
| **StepProgressStrip** | `ui/components/` | Visual workflow step progress indicator |
| **NumberPlateBadge** | `ui/components/` | Formatted license plate display badge |
| **CommonControls** | `ui/components/` | Shared Compose controls |
| **AddCarSheet** | `ui/sheets/` | Multi-step car intake wizard |
| **CarDetailSheet** | `ui/sheets/` | Full car detail editor |
| **QuickPlaceSheet** | `ui/sheets/` | Quick workshop place mover |
| **FloorRoundSheet** | `ui/sheets/` | Floor round overview |
| **FilterSortSheet** | `ui/sheets/` | Comprehensive filter & sort panel |
| **MenuSettingsSheet** | `ui/sheets/` | Settings, backup, CSV export |
| **ShiftSummarySheet** | `ui/sheets/` | End-of-shift summary |
| **CsvImportSheet** | `ui/sheets/` | CSV import interface |

---

## 📱 Screenshots

*(Add screenshots here)*

---

## 🔧 Development

### Code Style
- Kotlin official code style
- 4-space indentation
- Trailing commas in multi-line calls
- Descriptive names, domain-driven naming

### Git Commit Convention
Conventional Commits format:
```
<type>(<scope>): <description>
```

Types: `feat`, `fix`, `perf`, `refactor`, `style`, `test`, `build`, `chore`

Examples:
- `feat(ui): add PnD driver directory`
- `fix(build): enable shareable APK installation`
- `perf(viewmodel): remove idle nowTicker`
- `style: remove unused imports`

### Testing
- Unit tests for domain use cases under `src/test/`
- Instrumented tests under `src/androidTest/`
- Compose UI testing with `androidx.compose.ui.test`

---

## 📄 License

This project is proprietary to the ServiceDesk workshop management system.

---

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feat/your-feature`)
3. Commit changes following conventional commits
4. Push to the branch (`git push origin feat/your-feature`)
5. Open a Pull Request

---

## 📞 Support

For issues, feature requests, or questions, open an issue on GitHub.

---

*Built with ❤️ using Jetpack Compose, Room, Hilt, and Kotlin*