# ZouviroWiki Android

A modular, offline-first Android platform for game wikis.

## Overview

ZouviroWiki Android is the Android implementation of the ZouviroWiki platform, designed to provide standalone, fully offline game wiki applications using a shared and reusable architecture.

Each game wiki is organized as an independent application module, while common functionality and infrastructure are shared across the platform.

The first application is **Counter-Strike 2 Wiki**.

## Goals

- Fully offline functionality
- No backend or hosting requirements
- Modular architecture for multiple game wikis
- Reusable shared components and features
- Persian and English language support
- Light and dark themes
- Local search and favorites
- Native Android experience

## Technology Stack

- Kotlin
- Jetpack Compose
- Android SDK
- Room / SQLite
- DataStore
- Gradle

## Project Structure

- `apps/` - Standalone game wiki applications
- `core/` - Shared application components and infrastructure
- `games/` - Game-specific content and configuration
- `docs/` - Project documentation
- `gradle/` - Gradle configuration and build logic

## First Application

### Counter-Strike 2 Wiki

An unofficial, community-oriented offline reference application for Counter-Strike 2.

Not affiliated with or endorsed by Valve.

## License

License to be determined.
