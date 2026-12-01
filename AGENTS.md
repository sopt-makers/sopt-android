# sopt-android

## Before editing

Read the whole doc that matches your task before you start.

| Read | When |
| --- | --- |
| [docs/architecture.md](docs/architecture.md) | Adding a module, adding a dependency between modules, or touching `app` |
| [docs/screen.md](docs/screen.md) | Adding or changing a screen, Route, Screen, ViewModel, or UI state |
| [docs/ui.md](docs/ui.md) | Building UI with MDS components or the theme |
| [docs/navigation.md](docs/navigation.md) | Adding a Route, moving between screens, handling deeplinks or the back stack |
| [docs/data-layer.md](docs/data-layer.md) | Adding an API, DTO, or repository implementation |
| [docs/domain-layer.md](docs/domain-layer.md) | Deciding whether to add a UseCase |
| [docs/code.md](docs/code.md) | Writing comments, splitting files, or adding shared code |

## Boundaries

Ask first:

- Changing dependencies, `build-logic`, `buildSrc`, or `.github/workflows/`
- Adding local storage. Use DataStore, and decide how it is cleared on logout and account deletion.
- Changing existing code to match the docs. The docs describe new code, and some modules don't follow them yet.

## Security

Never hardcode API keys or passwords. Put them in `local.properties`.
Do not read or print `local.properties`, `google-services.json`, or release keys in `keystore/`.

## Writing docs

- Put a new rule in the one doc that matches its topic. Add a new doc to the table above.
- Keep personal workflow out of these docs. Put it in `CLAUDE.local.md` for Claude Code or `~/.codex/AGENTS.md` for Codex.
