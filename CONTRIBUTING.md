# Contributing

27AC should become an anticheat that a server owner can rely on. A contribution is good if it makes the plugin more reliable, and that isn't only code. Contributors are credited.

| Contribution | How |
|---|---|
| **Test in-game** (most needed) | Play with a normal client and note every flag: [specs](docs/specs/1-test-in-game.md) |
| **Report a false flag** | [Open an issue](https://github.com/Iridescent-shore-starshopping/27AC/issues/new/choose). A false flag is a bug |
| **Add a recording** | [Record normal play](docs/RECORDING.md). Every check is then tested on it |
| **Fix or test a check** | [Known issues of the existing checks](docs/specs/2-existing-checks.md) |
| **Write a new check** | [Planned checks](docs/OPEN_CHECKS.md) |

## Rules

- **Honest players come first.** If you aren't sure, don't flag.
- **Alerts only.** A check never kicks, bans or moves a player.
- **Understand what you submit.** Using an AI is fine, but you must be able to explain the change and answer questions about it.
- **Original code only.** Don't copy from other anticheats, and don't include Minecraft code or assets.
- **Say what you didn't test.** "Not tried in-game" is a useful sentence.
- Changes in `ac27/core` need a separate pull request, because they affect every check. If a check needs data that 27AC doesn't collect, report that in the issue first.

## Change a check

```mermaid
flowchart LR
  A[Read the spec] --> B[Comment on<br/>its issue] --> C[Write the<br/>tests] --> D[Change the<br/>check] --> E[Try it<br/>in-game] --> F[Pull request]
```

1. Read the spec. If there is no issue for it yet, open one. Comment before you start, so that two people don't do the same work.
2. Write a test for the cheat and for the honest cases under **Must not flag**.
3. Change the check until `./gradlew build` passes (on Windows: `.\gradlew.bat build`).
4. Try it on the [local test server](README.md#local-test-server), or write that you didn't.
5. Update the check's README and open a pull request.

You need [Git](https://git-scm.com) and Java 17 or newer. [Gradle downloads the rest](README.md#build-and-test).

## Add a new check

Copy two folders and rename them. The area is `movement`, `combat`, `world` or `protocol`, or a new one if none fits.

- `src/main/java/ac27/examples/fly` → `src/main/java/ac27/checks/<area>/<yourcheck>`
- `src/test/java/ac27/examples/fly` → `src/test/java/ac27/checks/<area>/<yourcheck>`

Then change the package, the class name, the rule, the README, and the name and author in `@CheckInfo`. 27AC finds the check by itself. [OPEN_CHECKS.md](docs/OPEN_CHECKS.md#what-a-check-can-use) lists the data it can use.

A new check stays marked as experimental until it has been tested with real players.

## Write a spec

Issues about checks use this structure:

| Part | What it says |
|---|---|
| **Detects** | What the cheating player does |
| **Current approach** or **Signal** | What the check looks at |
| **Must not flag** | Honest situations that look similar |
| **Done when** | The tests and checks that prove it works |
| **Known limits** | What it will still miss |
| **Scope** | How big it is, which data it needs, and the risk of false flags |

## Cheat clients

Please don't write, link or upload cheat clients or bypasses here. If you test with one, do it only on your own private server.
