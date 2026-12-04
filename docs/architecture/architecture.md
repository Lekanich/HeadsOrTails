# Heads or Tails: Architecture

## 1. Purpose

Heads or Tails is a plugin for IntelliJ Platform IDEs. It flips a virtual coin. The user starts the flip from the Tools menu. The plugin shows the result in a balloon notification.

## 2. User functions

The plugin has one function.

1. The user opens **Tools > Heads or Tails**.
2. The plugin flips a coin.
3. The plugin shows a balloon with the title "Heads or Tails".
4. The balloon shows a random funny subtitle.
5. The balloon shows the result: "Head", "Tail", or "Edge (I'm shocked too)".
6. The balloon shows the coin icon.

Other facts:

- The action has the id `lekanich.HeadsOrTailsAction`.
- The action is dumb-aware. It works while the IDE builds indexes.
- The plugin has no settings and no saved state.
- The plugin has 12 subtitles. One of them is empty.
- The plugin has English text only.

## 3. Odds

| Result | Probability                  |
|--------|------------------------------|
| EDGE   | About 1e-9                   |
| HEAD   | About 50%                    |
| TAIL   | About 50% (the remainder)    |

The method `flipCoin()` makes one random number with `Math.random()`.

- If the number is 1e-9 or less, the result is EDGE.
- If the number is less than 0.5 + 1e-10, the result is HEAD.
- Otherwise, the result is TAIL.

## 4. Project layout

```
HeadsOrTails/
├── build.gradle.kts            Build script
├── settings.gradle.kts
├── gradle.properties           Plugin and platform versions
├── gradle/libs.versions.toml   Version catalog
├── detekt-config.yml
├── config/checkstyle/          Checkstyle rules
├── README.md                   Plugin description and roadmap
├── CHANGELOG.md                Change notes
├── .github/                    CI workflows and release script
├── docs/architecture/          This document
└── src/
    ├── main/java/
    │   ├── icons/HeadsOrTailsIcons.java
    │   └── lekanich/
    │       ├── HeadsOrTailsAction.java
    │       └── HeadsOrTailsBundle.java
    ├── main/resources/
    │   ├── META-INF/plugin.xml
    │   ├── META-INF/pluginIcon.svg
    │   ├── icons/coin.svg
    │   ├── icons/coin_dark.svg
    │   └── messages/HeadsOrTailsBundle.properties
    └── test/java/lekanich/HeadsOrTailsActonTest.java
```

All code is Java. The build uses JVM toolchain 21. The plugin uses Lombok at compile time.

## 5. Components

### 5.1 HeadsOrTailsAction

File: `src/main/java/lekanich/HeadsOrTailsAction.java`

This class extends `AnAction`. It has three parts.

- **Enum `Coin`.** The values are `HEAD`, `TAIL`, and `EDGE`. Each value holds a bundle key.
- **Method `flipCoin()`.** This method is public and static. It returns one `Coin` value.
- **Method `notify`.** This method gets the notification group from `NotificationGroupManager`. It creates an information notification. The notification has a title, a subtitle, and the coin icon. The method shows the notification on the current project.

The method `actionPerformed` calls `flipCoin()`. It picks a random subtitle from `HeadsOrTailsBundle`. Then it calls `notify`.

### 5.2 HeadsOrTailsBundle

File: `src/main/java/lekanich/HeadsOrTailsBundle.java`

This class extends `AbstractBundle`. It is a singleton for `messages.HeadsOrTailsBundle`.

- `message(key, params...)` returns a text. The annotation `@PropertyKey` checks the key.
- `getFunnyIntrosSize()` returns the number of subtitles.
- `getFunnyIntrosByIndex(i)` returns one subtitle. The keys are `heads.or.tails.intro.m0.empty` to `m11`. The class holds them in a fixed array.

### 5.3 HeadsOrTailsIcons

File: `src/main/java/icons/HeadsOrTailsIcons.java`

This class holds the constant `COIN`. The constant loads `/icons/coin.svg`. The notification and `plugin.xml` use it.

### 5.4 Resources

- `messages/HeadsOrTailsBundle.properties` holds all user text. The keys are `heads.or.tails.head`, `.tail`, `.edge`, `.title`, and the 12 subtitle keys.
- `icons/coin.svg` is the coin icon.
- `icons/coin_dark.svg` is the dark-theme icon. No code uses it directly.
- `META-INF/pluginIcon.svg` is the icon for the plugin in the Marketplace.

## 6. plugin.xml

File: `src/main/resources/META-INF/plugin.xml`

| Item               | Value                                                              |
|--------------------|--------------------------------------------------------------------|
| Plugin id          | `lekanich.HeadsOrTails`                                            |
| Vendor             | Oleksandr Zhelezniak                                               |
| Dependency         | `com.intellij.modules.platform`                                    |
| Resource bundle    | `messages.HeadsOrTailsBundle`                                      |
| Notification group | `Heads or Tails`, display type `BALLOON`, title key `heads.or.tails.title` |
| Error handler      | `com.intellij.diagnostic.JetBrainsMarketplaceErrorReportSubmitter` |
| Action group       | `heads.or.tails`, added first in `ToolsMenu`                       |
| Action             | `lekanich.HeadsOrTailsAction`, text "Heads or Tails", description "Throw a coin" |

The plugin has no services, listeners, or settings pages.

## 7. Flow of one action

```
User clicks Tools > Heads or Tails
        |
        v
HeadsOrTailsAction.actionPerformed
        |-- flipCoin()                       -> Coin (HEAD, TAIL, or EDGE)
        |-- HeadsOrTailsBundle               -> random subtitle, result text
        |-- HeadsOrTailsIcons.COIN           -> icon
        v
notify()
        |-- NotificationGroupManager         -> group "Heads or Tails"
        v
Balloon notification on the current project
```

## 8. Build and release

- **Gradle plugins:** `java`, Kotlin, `org.jetbrains.intellij.platform`, `org.jetbrains.changelog`, detekt, and `checkstyle`.
- **Platform:** IntelliJ IDEA Community 2024.3. The value `pluginSinceBuild` is 243. The plugin has no `untilBuild`.
- **Description:** The build takes it from the "Plugin description" block in `README.md`.
- **Change notes:** The build takes them from `CHANGELOG.md`.
- **Verification:** The plugin verifier checks several IDE versions. Outside CI, it also checks the latest IDE.
- **Signing and publishing:** The build signs the plugin. It reads the publish token from `token.txt` if the file exists. It selects the channel from the pre-release label in the version.
- **CI** (`.github/workflows/build.yml`) has three jobs: `build`, `test` (runs `check`), and `verify` (runs `verifyPlugin`).
- **Cleanup** (`.github/workflows/cleanup.yml`) deletes old workflow runs.
- **Release** (`.github/scripts/release.sh`) pushes the release commit and the tag in one atomic push.
- **Dependabot** (`.github/dependabot.yml`) updates dependencies.

## 9. Tests

The project has one test: `HeadsOrTailsActonTest.checkRightnessOfFlipCoin`. It uses JUnit 4 and Hamcrest.

1. The test calls `flipCoin()` 1,000,000,000 times.
2. The test counts heads and tails.
3. The test checks that the difference is less than 0.2% of the total.

The command `./gradlew check` runs this test. The project has no platform fixture tests. No test covers the bundle or the notification.

## 10. Known limits

- `plugin.xml` hardcodes the action text and description. It does not read them from the bundle.
- The README description says "pick a side". The code has no side choice.
- The test class name has a typo: "Acton".
- The test takes a long time because it flips the coin one billion times.
- The build files keep some template settings, for example the `runIdeForUiTests` configuration and `println` calls during configuration.
