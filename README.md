# CineMatch

An Android movie discovery and recommendation app built with Kotlin, XML layouts and the TMDB API.

## Features

- Trending, upcoming, Indian-language and genre browsing
- Recommendations based on watchlist, watch history and ratings
- Search with filters and voice input
- Movie details, cast, trailers, similar titles and where to watch
- Watchlist, watch history, reviews and notifications
- Local accounts and profile management

## Tech stack

Kotlin, Android XML views, Material 3, Retrofit and Gson, Glide, SQLite. Minimum SDK 24.

## Setup

1. Open the project in Android Studio.
2. Get an API key from https://www.themoviedb.org/settings/api
3. Add it to `local.properties` in the project root:

       TMDB_API_KEY=your_key_here

4. Sync Gradle and run the `app` configuration.

Do not commit `local.properties`.

## Project layout

    app/src/main/java/...   activities, adapters, database and TMDB client
    app/src/main/res/       layouts, drawables, colors and themes

## Known limitations

- Accounts are stored on the device; there is no server.
- Password reset is a demo: email accounts receive the code as a local notification.
- The TMDB key is compiled into the app.

## Credits

This product uses the TMDB API but is not endorsed or certified by TMDB.
Icons: Material Icons (Apache License 2.0).
