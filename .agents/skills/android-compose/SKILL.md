---
name: android-compose
description: Jetpack Compose UI development patterns and best practices for the ServiceDesk project.
---

# Android Jetpack Compose Skill

This skill teaches the agent Android UI development using Jetpack Compose, following the patterns established in the ServiceDesk project (`com.raye.servicedesk.ui`).

## Project UI Structure

- **Screens**: `ui/screen/` — top-level composables (e.g., `ServiceDeskScreen.kt`)
- **Components**: `ui/components/` — reusable Compose components (e.g., `CarCard.kt`, `ExpressiveTopBar.kt`)
- **Sheets**: `ui/sheets/` — bottom sheet composables (e.g., `AddCarSheet.kt`, `CarDetailSheet.kt`)
- **State**: `ui/state/` — UI state classes (e.g., `ServiceDeskUiState.kt`)
- **ViewModels**: `ui/viewmodel/` — Hilt/ViewModel classes (e.g., `ServiceDeskViewModel.kt`)
- **Theme**: `ui/theme/` — Material3 theme (Color, Shape, Type, Theme)

## Guidelines

### 1. Use Material3 theming
Always reference theme values from `ui/theme/` (Color.kt, Shape.kt, Type.kt) rather than hardcoding colors or dimensions.

### 2. Follow existing component patterns
Look at `CarCard.kt`, `StepProgressStrip.kt`, and `CommonControls.kt` for established styling and state-hoisting patterns.

### 3. State hoisting
Composables should be stateless where possible. State is held in ViewModels and observed via `collectAsStateWithLifecycle()`.

### 4. Sheets for secondary actions
Use bottom sheets (`ui/sheets/`) for forms, filters, and detail views rather than navigating to new screens.

### 5. Compose imports
Use `androidx.compose.*` and `androidx.compose.material3.*` — avoid deprecated `androidx.compose.material` (Material2).

## Example: Adding a new Compose component

```kotlin
@Composable
fun MyComponent(
    title: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.padding(16.dp)) {
        Text(text = title, style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onAction) {
            Text("Action")
        }
    }
}
```

## When to activate

Activate this skill when writing or reviewing Compose UI code, theming, or component refactoring in the ServiceDesk project.