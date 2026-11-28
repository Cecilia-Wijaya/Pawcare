# PawCare 🐾

An Android app for reporting stray or injured animals and for pet adoption.

## Features
- Authentication (register and login)
- Report an animal: take a photo, pick the rescue location on a map, review, and submit
- View your own reports
- Adoption feed, animal detail, and a multi-step adoption form
- Shelter and animal data from a cloud database

## Tech Stack
Kotlin, Jetpack Compose (Material 3), Navigation Compose, CameraX, osmdroid (maps), Coil, Supabase (Auth, Postgrest, Storage).

## Architecture
Feature-based structure with ViewModel and repository layers.

## How to Run
1. Open the project in Android Studio
2. Add your own Supabase URL and key in `SupabaseConfig.kt`
3. Sync Gradle and run on an emulator or device
