# Contributing to NaijaHush

Thank you for helping improve **NaijaHush** by **Dronebug Technologies & Services**!

## Core Principles

1. **Stay 100% Offline**: Do not add `INTERNET` permission, cloud SDKs, analytics, or remote API calls.
2. **Respect Privacy & Platform Safety**: Avoid broad or prohibited permissions (e.g., `READ_CALL_LOG`, `RECEIVE_SMS`, `READ_SMS`). Prefer zero-permission Android system intents and pickers.
3. **Plain-Language UI**: Keep all user-facing copy friendly and free of developer jargon (avoid terms like `DB`, `SQLite`, `Room`, `API`, or `sync` in screens).
4. **No Fake Caller Data**: Never simulate or fabricate revealed numbers in the Unknown Caller Log.

## Development Workflow

1. Fork the repository and create a feature branch:
   ```bash
   git checkout -b feature/your-improvement
   ```
2. Make focused, well-structured changes following Kotlin & Jetpack Compose conventions.
3. Add or update unit tests in `app/src/test/java/com/example/` for any matching or logic changes.
4. Verify locally:
   ```bash
   ./gradlew :app:testDebugUnitTest
   ./gradlew :app:assembleDebug
   ```
5. Open a pull request describing your change clearly.

## License

By contributing to NaijaHush, you agree that your contributions will be licensed under the [MIT License](LICENSE).
