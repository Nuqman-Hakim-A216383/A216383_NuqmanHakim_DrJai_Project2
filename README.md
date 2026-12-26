# A216383_NuqmanHakim_DrJai_Project2: WhistleSafe

**WhistleSafe** is an Android app for reporting bribery attempts by enforcement officers (Polis, JPJ, Imigresen, Kastam). Users keep a private record of each incident on their phone. They can also share an anonymous alert with the community and see official corruption data.

## SDG theme
**SDG 16: Peace, Justice and Strong Institutions**, target **16.5: Substantially reduce corruption and bribery in all their forms.**

Many bribery attempts are never reported. Victims are afraid, they don't record the details while they remember them, and they don't know whether it happens to others too. WhistleSafe helps them:
- record the incident quickly and privately, with GPS location,
- see that they are not alone through anonymous community alerts,
- understand the bigger picture with live World Bank data,
- reach the official MACC (SPRM) channels.

## Features (8 screens + detail view)
| # | Screen | What it does | Technology |
|---|--------|--------------|------------|
| 1 | Utama (Home) | Status card, report count, main menu | Compose, ViewModel |
| 2 | Daftar Aduan | Report form: officer, badge no., location, amount, agency | State hoisting, validation |
| 3 | Senarai Aduan (+ Butiran) | Saved reports and a detail view of each | **Room** (offline) |
| 4 | Profil | Nickname and report statistics per agency | ViewModel state |
| 5 | Info & Panduan | How to report, SDG 16, official SPRM contacts | Compose |
| 6 | Pilihan | Anonymous mode, dark theme, delete all records | ViewModel, Room |
| 7 | Data Integriti | World Bank "Control of Corruption" scores (MY / SG / ID / TH) | **Retrofit REST API** |
| 8 | Komuniti | Live anonymous alerts from all users, filtered by agency | **Firebase Firestore** |

**Hardware sensor:** **GPS**. The "Guna lokasi semasa" button reads the location with `FusedLocationProviderClient` and turns it into an address with `Geocoder`.

## Data design: private vs shared
| Data | Stored in | Contains |
|------|-----------|----------|
| Full report | **Room** (on the phone only) | officer name, badge no., location, amount, agency |
| Community alert (opt-in) | **Firestore** (`community_alerts`) | agency, location, amount, time **only** |

The officer's name and badge number are **never** sent to the cloud. This protects the users and avoids publishing unverified accusations about named people.

## Architecture
```
UI (Compose screens)
   │  events ↓      ↑ StateFlow
ViewModels: AduanViewModel · DataViewModel · KomunitiViewModel
   │
Repositories: AduanRepository · IndicatorRepository · KomunitiRepository
   │                 │                       │
Room (DAO)      Retrofit (World Bank)    Firestore
```

## Tech stack
Kotlin · Jetpack Compose · Material 3 · Navigation Compose · ViewModel + StateFlow · Room (KSP) · Retrofit + Gson · Firebase Firestore · Google Play Services Location

## Setup
1. Clone this repository and open it in Android Studio.
2. Create a Firebase project, add an Android app with the package name from `app/build.gradle.kts` (`namespace`), and download **`google-services.json`** into the `app/` folder. *(This file is not in the repo.)*
3. In the Firebase console, create a **Firestore Database** (test mode for development).
4. Sync Gradle and run on an emulator or device (minSdk 24).
5. On the emulator, set a location under **Extended Controls → Location** before you press the GPS button.

### Firestore rules (example used for this project)
```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /community_alerts/{id} {
      allow read: if true;
      allow create: if request.resource.data.keys().hasOnly(['agency','location','amount','timestamp']);
    }
  }
}
```
These rules let users read alerts and add new ones, but **only with those four fields**. A document that contains an officer name is rejected, and nobody can edit or delete alerts.

## Data source
World Bank Open Data API, Worldwide Governance Indicators: *Control of Corruption: Estimate* (`GOV_WGI_CC_EST`). Free and needs no API key.

## Author
Nuqman Hakim (A216383) · TM2213 Mobile Programming · Instructor: Dr. Jai

AI assistance: Claude (Anthropic) helped with code structure and documentation. All code was reviewed, tested and explained by the author.
