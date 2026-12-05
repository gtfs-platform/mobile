# Skills

Skills used by agents working on the app.

## From outside: Android skills

Seven skills from Google's [Android skills](https://developer.android.com/tools/agents/android-skills) (`android/skills`), installed with Android CLI as files, not as a plugin. Licence: Apache 2.0, [`LICENSE.txt`](LICENSE.txt). They are unchanged copies of pack version 1.1.17123800, read in full before they were added on 2026-12-05 (gtfs-platform/mobile#6); all seven are Markdown instructions only.

| Skill | What it is for |
|---|---|
| `android-cli` | using the `android` command: run, screenshots, layout, previews, documentation, SDK |
| `navigation-3` | Navigation 3: guide, migration from Navigation 2, recipes |
| `edge-to-edge` | edge-to-edge activities and window insets in Compose |
| `testing-setup` | analysing and setting up a test stack |
| `jetpack-compose-performance` | auditing Compose performance |
| `android-permissions-security` | auditing permissions and exported components |
| `android-intent-security` | hardening Intents, PendingIntents and content providers |

They are written for any Android project. Where one of them disagrees with this repository, `CLAUDE.md` wins; the known disagreements are listed there.

Not installed: `r8-analyzer`. It ships Python scripts and asks for `pip install protobuf`, so it is more than instructions and waits for the user's approval.

Updating: a skill from outside is added or updated only with the user's approval. Read what changed first, then `android skills add <name> --project=. --agent=claude-code`.

## Our own

None yet (gtfs-platform/mobile#7).
