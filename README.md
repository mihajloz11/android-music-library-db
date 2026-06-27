# Android Music Library DB

Android app from a university course: a local music library on SQLite, with login, demo data and CRUD screens for artists, genres and songs.

## Project structure

- `app/src/main/java/com/mihajlo/musiclibrarydb/data/db` - SQLite schema and helper.
- `app/src/main/java/com/mihajlo/musiclibrarydb/data/model` - domain models.
- `app/src/main/java/com/mihajlo/musiclibrarydb/data/repo` - repository classes for database access.
- `app/src/main/java/com/mihajlo/musiclibrarydb/ui` - authentication and CRUD UI.
- `app/src/main/res/layout` - Android XML layouts.

## Features

- Register and login flow with stored session state.
- Local SQLite database with users, artists, genres, songs, playlists, and playlist-song mapping.
- Seeded demo artists, genres, songs, and playlist.
- List, create, edit, and delete flows for artists, genres, and songs.
- Material/AppCompat Android interface.

## Requirements

- Android Studio or Android Gradle Plugin compatible command-line setup.
- JDK 17 or newer.
- Android SDK 34.

## Build

```sh
./gradlew assembleDebug
```

On Windows:

```powershell
.\gradlew.bat assembleDebug
```

## Run

1. Open the project in Android Studio.
2. Sync Gradle.
3. Run the `app` configuration on an emulator or physical device.
4. Register a user, then manage artists, genres, and songs from the main menu.

## Notes

It talks to SQLite directly, without an ORM, so the schema and the queries are easy to follow.
