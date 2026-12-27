# 27AC

27AC is an open-source anticheat for Minecraft Paper servers. It watches what players' clients send, compares it with what the normal game can do, and **alerts staff** when something doesn't fit. It never kicks, bans or moves anyone.

The aim is an anticheat that a server owner can rely on, maintained and improved by a community.

> **Status: experimental, not ready for a public server.** 12 checks work against simulated players on a real Paper server. **No check has been tested with a real Minecraft client yet**, so nobody knows how often they flag honest players. Don't punish anyone because of an alert.

```mermaid
flowchart LR
    client --> packets --> PacketEvents --> events[normalized events] --> checks --> flag --> alert[staff alert]
    events --> recorder --> replay[replay tests]
```

## Principles

- **Honest players come first.** A false flag is a bug. A missed cheat is a known issue.
- **Alerts only.** Staff decide what to do.
- **Every check is understandable, tested and configurable.** Its README says what it detects, how, and what it misses.
- **Original code only.**

## Status of each check

| Check | Detects | Simulated players | Real client |
|---|---|---|---|
| [Speed](src/main/java/ac27/checks/movement/speed/README.md) | moving sideways faster than possible | tested | **untested** |
| [NoFall](src/main/java/ac27/checks/movement/nofall/README.md) | faking ground contact to avoid fall damage | tested | **untested** |
| [Velocity](src/main/java/ac27/checks/movement/velocity/README.md) | ignoring knockback | tested | **untested** |
| [Reach](src/main/java/ac27/checks/combat/reach/README.md) | hitting from too far away | tested | **untested** |
| [No Swing](src/main/java/ac27/checks/combat/noswing/README.md) | hitting without moving the arm | tested | **untested** |
| [Click Rate](src/main/java/ac27/checks/combat/clickrate/README.md) | clicking faster than a person can | tested | **untested** |
| [Click Variance](src/main/java/ac27/checks/combat/clickvariance/README.md) | clicking with a perfectly even rhythm | tested | **untested** |
| [FastBreak](src/main/java/ac27/checks/world/fastbreak/README.md) | breaking blocks too fast | tested | **untested** |
| [FastPlace](src/main/java/ac27/checks/world/fastplace/README.md) | placing blocks too fast | tested | **untested** |
| [Timer](src/main/java/ac27/checks/protocol/timer/README.md) | running the game too fast | tested | **untested** |
| [Bad Packets](src/main/java/ac27/checks/protocol/badpackets/README.md) | sending impossible values | tested | **untested** |
| [Fly (demo)](src/main/java/ac27/examples/fly/README.md) | hovering or rising in the air | tested | **untested** |

**Simulated** means that a script sent packets to a real Paper 26.3 server: each check caught its cheat, and scripted honest play gave no flags.

**Not tested in real play:**

- honest play by people, including real clicking and mouse movement
- real or changing ping, and targets that move
- vehicles, elytra, explosions, spears, and knockback in water, in cobwebs or on ladders
- many players at once, and the effect on server performance

[Testing the existing checks in-game](docs/specs/1-test-in-game.md) is the most useful thing to do right now. It comes before adding new checks.

## For server owners

| Command | What it does |
|---|---|
| `/27ac flags <player>` | Shows a player's flags since they joined |
| `/27ac reload` | Applies changes in `plugins/27AC/config.yml`, where every check can be adjusted or turned off |
| `/27ac record start` and `stop` | [Records yourself](docs/RECORDING.md), to use as a test |

Operators can use the commands (`27ac.admin`) and see alerts (`27ac.alerts`).

## Versions

| Minecraft / Paper | PacketEvents | Java |
|---|---|---|
| 26.3 | 2.15.1 | 25 |

## Build and test

The plugin is built for Java 25, and the server needs Java 25 too. To start the build, Java 17 or newer is enough: Gradle downloads Java 25 if you don't have it. If that download fails, run the command again.

```
./gradlew build
```

The plugin jar is written to `build/libs/`.

## Local test server

```
./gradlew runServer
```

This downloads Paper and PacketEvents, then starts a server with 27AC installed. The first run stops and asks you to accept the [Minecraft EULA](https://aka.ms/MinecraftEULA): read it, set `eula=true` in `run/eula.txt`, and run the command again. Then join `localhost` with Minecraft 26.3.

Only your own computer can join. Paper's own flight kick is turned off on this server, so that 27AC gets to catch flying players. To see alerts, type `op YourName` in the server console, and play in survival mode because creative players are allowed to fly.

## Contributing

Fixes, false-flag reports, recordings, tests and new checks are all equally valuable. Start with [CONTRIBUTING.md](CONTRIBUTING.md).

| Specs | What's in there |
|---|---|
| [Test in-game](docs/specs/1-test-in-game.md) | What to try with a real client, for each check |
| [Existing checks](docs/specs/2-existing-checks.md) | Known issues of the checks above |
| [New checks](docs/OPEN_CHECKS.md) | 26 planned checks, and the data they need |

## License

[MIT](LICENSE). 27AC needs [PacketEvents](https://github.com/retrooper/packetevents), a separate plugin licensed under GPL-3.0. It isn't included in the 27AC jar.

27AC is not affiliated with Mojang or Microsoft.
