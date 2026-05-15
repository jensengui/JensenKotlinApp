# CLAUDE.md

This file provides guidance to Claude Code when working with code in this repository.

## Project Overview

This is a new Android project built from scratch.

Current project state:

- Project name: JensenKotlinApp
- Current package: `com.example.jensenkotlinapp`
- Current state: Android Studio generated single-module Compose app
- Current entry point: `MainActivity.kt`
- Current theme package: `ui/theme/`
- Current UI: Jetpack Compose + Material 3
- Current build system: Gradle Kotlin DSL + Version Catalog
- Version catalog: `gradle/libs.versions.toml`

Current known build versions:

- Kotlin: 2.2.10
- Android Gradle Plugin: 9.2.1
- Compose BOM: 2026.02.01
- minSdk: 26
- targetSdk: 36
- compileSdk: 36
- Java source/target compatibility: Java 11

Do not change AGP, Gradle, Kotlin, Compose BOM, minSdk, targetSdk, compileSdk, or Java compatibility unless explicitly requested.

## Target Architecture

The target architecture is a large-scale modern Android architecture:

- Language: Kotlin
- UI: Jetpack Compose
- Architecture: MVVM + UDF + Clean Architecture
- Async: Coroutines + Flow + StateFlow
- Dependency Injection: Hilt
- Network: Retrofit + OkHttp
- Local Database: Room
- Preferences: DataStore
- Image Loading: Coil
- Build: Gradle Kotlin DSL + Version Catalog + Convention Plugins
- Module Style: Multi-module / Componentized Architecture

Do not create Java files unless explicitly requested.

Do not use MVP, MVC-style Activity-heavy architecture, or large inheritance-based BaseActivity/BaseFragment/BasePresenter patterns.

## Build & Test Commands

Use these commands to verify changes.

```bash
# Full debug build
./gradlew assembleDebug

# Run all unit tests
./gradlew test

# Run debug unit tests
./gradlew testDebugUnitTest

# Run instrumented tests, requires emulator or device
./gradlew connectedCheck

# Run a single unit test class
./gradlew test --tests "com.example.jensenkotlinapp.ExampleUnitTest"

# Run a single instrumented test class
./gradlew connectedDebugAndroidTest --tests "com.example.jensenkotlinapp.ExampleInstrumentedTest"

# Lint
./gradlew lint

# Debug lint
./gradlew lintDebug

# Clean
./gradlew clean
```

Prefer targeted commands when possible. Do not run expensive commands without explaining why.

## Target Module Structure

The current project may start as a single `:app` module, but the target architecture is:

- `:app`
- `:build-logic`
- `:core:common`
- `:core:model`
- `:core:designsystem`
- `:core:ui`
- `:core:navigation`
- `:core:network`
- `:core:database`
- `:core:datastore`
- `:core:analytics`
- `:core:logging`
- `:core:security`
- `:core:testing`
- `:domain:*`
- `:data:*`
- `:feature:*`

The project should evolve from the Android Studio generated single-module app into this multi-module architecture in small, verifiable steps.

Do not create many empty modules without a reason. Prefer creating modules around real infrastructure or real business capabilities.

## Module Responsibilities

### app

The `:app` module is only responsible for application assembly.

Allowed responsibilities:

- Application entry point
- MainActivity
- App-level theme mounting
- Top-level navigation host
- Hilt application setup
- Wiring feature modules, data modules, and navigation

Forbidden responsibilities:

- Business logic
- Repository implementation
- DataSource implementation
- Retrofit API definitions
- Room DAO implementation for business-specific tables
- Complex UI components that belong in feature or core modules

### build-logic

The `:build-logic` module contains Gradle convention plugins.

Use convention plugins to avoid duplicating Gradle configuration across modules.

It should centralize:

- Android application module config
- Android library module config
- Kotlin library module config
- Compose config
- Hilt config
- KSP config
- Testing config
- Lint config

### core modules

Core modules contain stable, reusable, non-business-specific infrastructure.

`core:common`:

- Result wrappers
- Error model
- Coroutine dispatcher provider
- Common extensions
- Common utilities

`core:model`:

- Shared domain-level models
- Stable cross-feature models
- No DTO
- No Room Entity
- No Compose state classes

`core:designsystem`:

- App theme
- Colors
- Typography
- Shapes
- AppButton
- AppTextField
- AppDialog
- AppTopBar
- Loading/empty/error visual components

`core:ui`:

- UI helper components
- State rendering helpers
- Compose modifiers
- Preview utilities
- Generic UI state containers

`core:navigation`:

- App route definitions
- Navigation contracts
- Navigation event abstractions
- Shared destination declarations

`core:network`:

- Retrofit/OkHttp setup
- Network config
- Interceptors
- Auth header injection
- Network error conversion
- API response wrapper
- Serialization setup

Do not put business-specific API interfaces here.

`core:database`:

- Room database setup
- Common database config
- Migrations
- Common converters

Business-specific DAO and Entity classes should usually live in the corresponding `data:*` module unless they are truly shared.

`core:datastore`:

- DataStore setup
- App preference storage
- User/session preference storage abstraction where appropriate

`core:analytics`:

- Analytics abstraction
- Event tracking interfaces
- Implementation-independent analytics contracts

`core:logging`:

- App logging abstraction
- Debug logging utilities

`core:security`:

- Encryption helpers
- Token/security-related abstractions
- Sensitive local storage helpers

`core:testing`:

- Test dispatchers
- Fake repositories
- Test rules
- Flow test helpers
- Compose test helpers

### domain modules

Domain modules contain business rules, repository interfaces, and use cases.

Example:

- `:domain:auth`
- `:domain:user`
- `:domain:content`
- `:domain:payment`

Domain modules may contain:

- Repository interfaces
- UseCase classes
- Business rules
- Domain-specific models if not shared enough for `core:model`

Domain modules must not depend on:

- Android UI
- Compose
- Activity
- Fragment
- Retrofit
- OkHttp
- Room
- DataStore
- Feature modules
- Data modules

### data modules

Data modules contain data implementation details.

Example:

- `:data:auth`
- `:data:user`
- `:data:content`
- `:data:payment`

Data modules may contain:

- Repository implementations
- RemoteDataSource
- LocalDataSource
- Retrofit API interfaces
- DTO classes
- Room Entity classes
- DAO classes
- Mapper classes
- Hilt binding modules

Data modules implement repository interfaces defined in domain modules.

### feature modules

Feature modules contain UI and presentation logic.

Example:

- `:feature:login`
- `:feature:home`
- `:feature:mine`
- `:feature:settings`
- `:feature:search`
- `:feature:detail`

Feature modules may contain:

- Compose screens
- Route composables
- ViewModels
- UiState
- UiAction
- UiEffect
- Feature-specific UI components
- Feature navigation registration

Feature modules must not depend on:

- Other feature modules
- Data modules
- Retrofit
- Room
- DataStore implementation
- Concrete Repository implementations

## Dependency Rules

The following dependency rules are mandatory.

1. Feature modules must not depend on other feature modules.
2. Feature modules must not directly depend on data modules.
3. Feature modules may depend only on domain modules and core modules.
4. Domain modules must not depend on data, feature, Compose, or Android UI.
5. Data modules implement Repository interfaces defined in domain modules.
6. App module wires feature, data, navigation, and dependency injection.
7. Core modules must not depend on business modules.
8. DTO, Entity, Domain Model, and UiState must be separated.
9. UI must not directly access Retrofit, Room, DataStore, SharedPreferences, or file/network/database APIs.
10. ViewModel must not hold Context, Activity, Fragment, NavController, View, or Composable references.
11. Composable functions should only render UI and report user actions.
12. Pages must use UiState, UiAction, and UiEffect.
13. Network errors, business errors, and auth expiration must use a unified error model.
14. New business capabilities should usually be implemented through feature/domain/data modules.
15. Prefer `implementation` over `api` in Gradle dependencies unless the dependency must be exposed to downstream modules.

## Standard Page Structure

Each feature screen should use this structure:

```text
feature/xxx/
├── XxxRoute.kt
├── XxxScreen.kt
├── XxxViewModel.kt
├── XxxContract.kt
├── component/
└── navigation/
```

`XxxContract.kt` must define:

- `XxxUiState`
- `XxxUiAction`
- `XxxUiEffect`

Recommended responsibilities:

### XxxRoute.kt

- Connects ViewModel to Screen
- Collects StateFlow with lifecycle awareness
- Collects one-time UiEffect
- Handles navigation callbacks passed from the app navigation layer

### XxxScreen.kt

- Pure Compose UI
- Stateless where possible
- Receives UiState
- Sends user actions through `onAction`
- Does not access ViewModel directly
- Does not perform navigation directly
- Does not contain business logic

### XxxViewModel.kt

- Exposes `StateFlow<XxxUiState>`
- Receives `XxxUiAction`
- Emits `XxxUiEffect` through Channel or SharedFlow
- Calls UseCase
- Does not depend on concrete RepositoryImpl or DataSource
- Does not hold Android Context, Activity, Fragment, or NavController

### XxxContract.kt

Contains page contract only:

- UiState
- UiAction
- UiEffect

## Standard Data Flow

The standard data flow is:

```text
UI Action
-> ViewModel
-> UseCase
-> Repository interface
-> RepositoryImpl
-> RemoteDataSource / LocalDataSource
-> DTO / Entity
-> Mapper
-> Domain Model
-> UiState
-> Compose Screen
```

Do not skip layers for convenience unless explicitly justified and approved.

## Compose Rules

Use Jetpack Compose as the default UI framework.

Rules:

1. Prefer stateless composables.
2. State should be hoisted where appropriate.
3. Screen composables receive UiState and event callbacks.
4. Route composables may access ViewModel.
5. Use lifecycle-aware state collection.
6. One-time events such as navigation, toast, snackbar, and dialog triggers should use UiEffect, not persistent UiState.
7. Avoid business logic inside Composable functions.
8. Avoid direct dependency injection inside deeply nested Composables.
9. Reusable visual components should go into `core:designsystem` or `core:ui`.
10. Feature-specific components should remain inside the feature module.

## ViewModel Rules

ViewModels are responsible for presentation logic and UI state production.

Rules:

1. ViewModel exposes immutable StateFlow.
2. ViewModel receives UiAction.
3. ViewModel calls UseCase.
4. ViewModel maps domain result to UiState.
5. ViewModel emits one-time UiEffect for navigation, toast, snackbar, and other one-off events.
6. ViewModel must not hold Context, Activity, Fragment, View, NavController, or Composable references.
7. ViewModel must not directly call Retrofit API, Room DAO, DataStore, or file APIs.
8. ViewModel must not depend on RepositoryImpl or DataSource classes.

## Domain Rules

UseCases should represent business operations.

Examples:

- `LoginUseCase`
- `LogoutUseCase`
- `ObserveLoginStateUseCase`
- `GetUserProfileUseCase`
- `RefreshTokenUseCase`

UseCases should be small and focused. Avoid creating generic BaseUseCase abstractions unless there is a strong reason.

Repository interfaces belong in domain modules.

## Data Rules

Data layer owns data implementation details.

Rules:

1. Retrofit API interfaces live in data modules.
2. DTO classes live in data modules.
3. Room Entity classes live in data modules unless truly shared.
4. RepositoryImpl lives in data modules.
5. DataSource classes live in data modules.
6. Mapper classes convert DTO/Entity to Domain Model.
7. Do not expose DTO or Entity to domain or feature modules.
8. RepositoryImpl should return Domain Model or AppResult<Domain Model>, not DTO.

## Error Handling

Use a unified error model.

Recommended categories:

- Network unavailable
- Timeout
- Unauthorized/auth expired
- Server error
- Business error
- Serialization error
- Unknown error

Do not let raw Retrofit exceptions, OkHttp exceptions, SQL exceptions, or serialization exceptions leak into UI.

Feature UI should receive user-displayable error information through UiState or UiEffect.

## Navigation Rules

Feature modules must not directly depend on other feature modules.

Navigation should be coordinated through:

- app-level NavHost
- core navigation contracts
- feature navigation registration functions

ViewModel must not hold NavController.

Feature Screen must not directly navigate to another feature. It should emit UiEffect or call navigation callbacks passed from Route/app navigation.

## Gradle Rules

Use Gradle Kotlin DSL.

Use version catalog for dependency versions.

Use convention plugins in `build-logic` for repeated configuration.

Rules:

1. Do not duplicate the same Android/Kotlin/Compose/Hilt config across every module.
2. Prefer convention plugins.
3. Prefer `implementation` over `api`.
4. Do not upgrade Gradle, AGP, Kotlin, Compose BOM, Hilt, KSP, compileSdk, targetSdk, or minSdk unless explicitly requested.
5. When adding a new module, update `settings.gradle.kts`.
6. When adding dependencies, use `gradle/libs.versions.toml`.
7. Keep domain modules as pure Kotlin modules when possible.
8. Keep feature modules independent.
9. Do not introduce unnecessary third-party libraries.

## Testing Rules

Prefer testable architecture.

Recommended tests:

- ViewModel unit tests
- UseCase unit tests
- Repository tests
- Mapper tests
- DataSource tests
- Compose UI tests for important screens
- Navigation tests for important flows

Use `core:testing` for shared test utilities.

Do not make code harder to test by introducing unnecessary singletons, static state, or hidden global dependencies.

## Security and Sensitive Files

Do not read, modify, print, or expose sensitive files unless explicitly requested.

Sensitive files include:

- `.env`
- `.env.*`
- `local.properties`
- `keystore.properties`
- `*.jks`
- `*.keystore`
- `google-services.json`
- `agconnect-services.json`
- production signing configs
- production API keys
- production secrets

Do not commit secrets or credentials.

## Before Editing Code

Before editing code, explain:

1. Affected modules
2. Whether dependency rules are respected
3. New files/classes to be created
4. Data flow
5. Risks
6. Verification commands

If the requested change may violate architecture rules, explain the issue and propose a compliant alternative before editing.

## After Editing Code

After editing code, summarize:

1. Changed files
2. Created modules/classes
3. Architecture compliance
4. Recommended Gradle verification commands
5. Manual verification points
6. Any remaining risks

## Claude Code Workflow

For large changes, do not modify files immediately.

First provide a plan, including:

1. Current project state
2. Target module structure
3. Gradle changes
4. File tree changes
5. Dependency graph
6. Verification plan

Then wait for confirmation unless the user explicitly asks to proceed.

For small changes, still respect architecture rules and summarize the change.

## Forbidden Patterns

Do not introduce:

- Java files
- MVP
- BasePresenter
- Large BaseActivity/BaseFragment inheritance hierarchy
- UI directly calling Retrofit
- UI directly calling Room
- UI directly reading DataStore
- ViewModel holding Context
- ViewModel holding NavController
- DTO exposed to UI
- Entity exposed to UI
- Feature depending on another feature
- Feature depending on data
- Domain depending on Android UI
- Global EventBus
- Unnecessary reflection-based routing
- Unnecessary self-made network framework
- Unnecessary self-made database framework
