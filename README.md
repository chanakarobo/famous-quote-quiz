## Run it

1. Open the project in Android Studio and run the `app` configuration (debug).
2. Log in with **`candidate` / `quiz2026`**.

## Modules

1.app
2.data
3.domain
4.mock-server(mockserver a separate module for the in-app mock backend the assessment asks for)

## Architecture

Clean Architecture with MVI in the presentation layer.

```
Screen ──Intent──► ViewModel ──► Use case ──► Repository ──► Room / DataStore / API
   ▲                   │
   └──     State    ───┘
```

- **domain:** pure Kotlin. Models, use cases and repository interfaces. No Android code, so the quiz rules are unit tested with plain JUnit.
- **data:** implements the repository interfaces with Retrofit, Room and DataStore.
- **app:** Compose screens and ViewModels. Each screen has one immutable **State**, receives user actions as **Intents**, and sends one-time **Effects** (navigation, snackbar).
- `app` and `data` depend on `domain`, and `domain` depends on nothing.

## Key decisions

- **Mock server:** an OkHttp interceptor, so requests go through the real Retrofit stack. A real server only needs a new base URL.
- **Silent refresh:** `AuthInterceptor` refreshes the token once on a 401 and logs out only if the refresh itself gets a 401.
- **Two OkHttp clients:** login and refresh use a client without `AuthInterceptor`, so a wrong password never triggers a refresh and there is no circular dependency.
- **Token storage:** encrypted with a Keystore key and saved in DataStore.
- **Offline-first:** quotes are downloaded once into Room in one transaction. After that the quiz works without network.
- **Quiz state:** the running quiz is saved in Room, so it survives rotation and process death, including the open dialog.
- **Cross-tab sync:** logout is observed as state one-time actions go through an event bus.
- **DI:** Hilt, with `:data` classes kept `internal` behind domain interfaces.


