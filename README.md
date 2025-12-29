# DerBurner [![Implemented with Codex](https://img.shields.io/badge/Implemented%20with-Codex-6A5ACD?logo=openai&logoColor=white)](https://github.com/openai/codex)

DerBurner is an Android app for “burning” emails: sign in to an IMAP or POP3 account, browse your messages, and permanently delete the ones you want gone—with a satisfying burn/ash animation as feedback.

## User flow

1. **First run:** a setup wizard collects the mail server details and credentials.
2. **Mailbox:** the user sees a list of emails.
3. **Burn:** the user selects an email to burn.
4. **Confirm:** an “Are you sure?” dialog prevents accidental deletion.
5. **Delete + animate:** after confirmation the email is deleted on the server and a burning animation plays.
6. **Ashes:** when finished, the user sees a pile of ashes until they tap **Done**.

## Status

This repo currently contains only project docs. The Android project scaffold and app code will be added next.

## Tech stack (planned)

- **Language:** Kotlin
- **UI:** Jetpack Compose + Material Design 3 (`androidx.compose.material3`)
- **Mail access:** Jakarta Mail via Eclipse Angus Mail (IMAP + POP3)

## Destructive action notes

Burning is intentionally destructive. Depending on the protocol/server, deletion semantics can vary (for example: IMAP delete + expunge vs. moving to a Trash folder). DerBurner should always treat “burn” as irreversible and require explicit confirmation.

## Development

### Prerequisites

- Android Studio (latest stable)
- JDK 17+
- Android SDK (emulator or device)

### Build & run

Once the Android project scaffold exists in this repo, typical Gradle commands should work:

- `./build.sh` (recommended in WSL/CI; handles Android SDK env vars)
- `./gradlew assembleDebug`
- `./gradlew installDebug`

## Architecture principles (project-wide)

- Keep the solution lean; avoid premature abstractions.
- Prefer small, reusable modules and helpers (e.g. a shared `src/lib/` area) instead of duplicating logic across screens.
- Favor pure, testable functions with explicit inputs/outputs; minimize hidden global state and side effects.
