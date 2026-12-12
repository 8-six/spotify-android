# spotify-android (Quackify fork): agent rules

Fork of [23fpsz/Quackify](https://github.com/23fpsz/Quackify): a native Android music client
(Jetpack Compose, Material 3, no WebView). `CLAUDE.md` is a symlink to this file; edit this one.
Remotes: `origin` = 8-six/spotify-android, add `upstream` = 23fpsz/Quackify to pull changes.

## Read first

- `README.md` for features and flavors; `DISCLAIMER.md` for legal scope; `.devin/wiki.json` for the upstream project map.
- `TODO.md` for parity gaps, design cleanup, performance priorities and verification.
- Keep changes small and in the style of the surrounding module. Don't reformat files you aren't changing.

## Toolchain

Gradle wrapper (9.9), AGP 9.5, Kotlin 2.4, compileSdk 37.2, minSdk 24, JDK 21 (`mise install`).
Versions live in `gradle/libs.versions.toml`; don't hard-code coordinates in a module.
Local setup: `mise install && mise trust && mise run sdk`.

## Modules

| Module | Role |
| --- | --- |
| `:app` | Application, flavors, navigation shell |
| `:ui` | Shared Compose components and theme |
| `:krespot-model` | Data models |
| `:krespot-core` | Core utilities |
| `:krespot-api` | Network API |
| `:krespot-library` | Library (playlists, albums) |
| `:krespot-connect` | Connect / session |
| `:krespot-player` | Playback |

## Commands

```bash
./gradlew assembleStandardDebug      # build (flavors: standard, spotify, apple; pick one)
./gradlew installStandardDebug       # install on a device
./gradlew testStandardDebugUnitTest  # JVM tests
./gradlew lintStandardDebug          # Android lint
```

Run the build and tests for every module you touched before committing.

## Emulator

Use `scripts/emulator.sh` only (AVD `quackify`, headless, cgroup-capped; refuses to start under 6 GB free).
Run `./gradlew --stop` first, then `scripts/emulator.sh start | install | launch | shot /tmp/x.png | stop`.
Debug package: `com.quackify.app.debug`. Always `stop` when done; do not build and run it together under ~8 GB free.
The app needs a Spotify login: never use the developer's credentials; only the login screen is testable without one.
Don't `pkill -f` a pattern that appears in your own command line.

## Rules

- UI text goes in `strings.xml`; no logic in composables; touch targets at least 48dp.
- For Android UI work, read the matching guides in [`.agents/skills/`](.agents/skills/README.md) before editing. Follow their Compose, accessibility, layout and motion guidance. Use the existing Encore theme, dark surfaces, artwork-led hierarchy and green playback accents for the Spotify-inspired look.
- Reuse shared Encore controls. Measure performance changes against a repeatable journey; preserve playback, account isolation and accessibility.
- Never commit secrets, tokens, cookies or account data; never log them.
- Commits are unsigned for agents: `git -c commit.gpgsign=false commit`.
- Push over HTTPS with the gh credential helper if SSH signing blocks you:
  `GIT_CONFIG_GLOBAL=/dev/null GIT_CONFIG_SYSTEM=/dev/null git -c credential.helper='!gh auth git-credential' push https://github.com/8-six/spotify-android.git <branch>`.
