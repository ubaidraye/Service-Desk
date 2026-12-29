---
name: android-gradle
description: Android Gradle build configuration, dependencies, and module setup for the ServiceDesk project.
---

# Android Gradle Skill

This skill teaches the agent Android build configuration patterns used in the ServiceDesk project.

## Project Build Structure

- **Root**: `build.gradle.kts` (root-level plugins and repositories)
- **App module**: `app/build.gradle.kts` (app-specific plugins, dependencies, build types)
- **Settings**: `settings.gradle.kts` (module inclusion, plugin repositories)
- **Properties**: `gradle.properties` (build flags, memory, Kotlin settings)

## Guidelines

### 1. Kotlin DSL
All build files use `.kts` (Kotlin DSL), not Groovy.

### 2. Catalog dependencies
Use Gradle version catalogs (`libs.versions.toml`) if available, otherwise declare dependencies explicitly in `app/build.gradle.kts`.

### 3. Plugins used
- `com.android.application`
- `org.jetbrains.kotlin.android`
- `com.google.devtools.ksp` (Kotlin Symbol Processing for Room/DI)
- `com.google.dagger.hilt.android` (if Hilt is used)

### 4. Build types
Debug and release variants are configured in `app/build.gradle.kts`. Signing config for release comes from `local.properties` or environment variables.

### 5. Namespace
The app namespace is `com.raye.servicedesk` (defined in `app/build.gradle.kts` or `AndroidManifest.xml`).

## Example: Adding a dependency

```kotlin
// app/build.gradle.kts
dependencies {
    implementation(libs.androidx.compose.ui)
    implementation(project(":data")) // if multi-module
}
```

## When to activate

Activate this skill when modifying build files, adding dependencies, configuring build types, or troubleshooting Gradle sync/build issues.