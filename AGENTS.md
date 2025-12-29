## Quick Start for Agents

- Read these before larger changes:
  - `README.md` – product and architecture overview.
  - `DesignDecisions.md` – dated history of feature‑level decisions (context,
    not hard rules).
- New general rules (architecture, tooling, global UX) belong in this file and
  `README.md`. Feature‑specific decisions go into `DesignDecisions.md`.

## Architecture & Code Style

- Prefer simple, lean solutions; avoid premature abstractions.
- Keep modules small and reusable; share logic via helpers (for example under
  `src/lib/`) instead of duplicating it across views.
- Favour pure, testable functions and explicit inputs/outputs; minimise hidden
  global state and side effects.

## Technology Guardrails

@TODO

## Environment & Tools

- Work in WSL with standard Linux tools
- Git is read‑only for agents (`git log`, `git blame`); humans handle staging
  and commits.

## Testing Checklist

@TODO