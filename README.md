# WhistleSafe (A216383_NuqmanHakim_DrJai_Project2)

WhistleSafe is an Android app for reporting bribery safely, built with Kotlin and Jetpack Compose for TM2213 Mobile Programming, Project 2.

## SDG theme

SDG 16: Peace, Justice and Strong Institutions. The app helps people report bribery and stay aware of corruption.

## Features

- Bribery complaint form (officer name, badge number, location, amount and agency)
- Complaint list stored privately on the phone with Room, available offline
- Live corruption data from the World Bank public API using Retrofit
- GPS location using the phone's sensor
- "Komuniti" screen for anonymous community alerts using Firebase Firestore
- Multiple screens with Navigation Compose and a ViewModel

## Setup

1. Clone this repository and open it in Android Studio.
2. Create a Firebase project and add an Android app using the `applicationId` in `app/build.gradle.kts`.
3. Enable Cloud Firestore.
4. Download `google-services.json` and place it in the `app/` folder. It is not included in this repository.
5. Sync Gradle, then run on an emulator or phone.
6. Allow location permission when asked. An internet connection is needed for the API and Firestore screens.
