# Design Decisions

This document records dated, high-level decisions for context (not hard rules).

## 2025-12-29 — Kotlin + Compose Material 3 + Angus Mail

**Decision**

- Use **Kotlin** for app development.
- Build the UI with **Jetpack Compose** using **Material Design 3** (`androidx.compose.material3`).
- Use **Jakarta Mail** via **Eclipse Angus Mail** for **IMAP + POP3** access.

**Rationale**

- Kotlin is the recommended modern language for Android and unlocks the full Jetpack ecosystem (especially Compose).
- Compose is the modern Android UI toolkit and Material 3 in Compose provides the most up-to-date Material components.
- Angus Mail is the current Jakarta Mail implementation and explicitly supports Android, covering the IMAP/POP3 protocols DerBurner needs.

**Notes**

- Some providers require OAuth2 (instead of plain user/password). Authentication options should be designed so the app can support both.
- Deletion semantics differ by server/protocol (e.g. IMAP delete+expunge vs. moving to Trash); the UX must treat “burn” as irreversible either way.

**Alternatives considered**

- Java + Views + Material Components (works, but less aligned with modern Android tooling and slower for rapid UI iteration).
- Legacy JavaMail-for-Android artifacts (older line; prefer the Eclipse successor where possible).
- Reusing a full mail-client stack (e.g., Thunderbird/K-9 components): potentially more robust, but heavier than needed for DerBurner’s narrow feature set.

