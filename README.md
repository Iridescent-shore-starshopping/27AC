# 27AC

A community-built anticheat plugin for Paper servers. The checks are written by contributors.

**Write a check, get your name on it.** [26 checks are open](docs/OPEN_CHECKS.md), and [you don't need experience](CONTRIBUTING.md).

> **Status: experimental.** 27AC has 11 simple starter checks and a demo. They were tested with simulated players on a real Paper server, but not yet with many real ones. Don't punish anyone because of an alert alone.

```mermaid
flowchart LR
    client --> packets --> PacketEvents --> events[normalized events] --> checks --> flag --> alert[staff alert]
    events --> recorder --> replay[replay tests]
```

27AC only alerts staff, in chat and in the console. It never kicks or bans on its own.

## What it catches today

| Area | Checks |
|---|---|
| Movement | [Speed](src/main/java/ac27/checks/movement/speed/README.md), [NoFall](src/main/java/ac27/checks/movement/nofall/README.md), [Velocity](src/main/java/ac27/checks/movement/velocity/README.md), [Fly (demo)](src/main/java/ac27/examples/fly/README.md) |
| Combat | [Reach](src/main/java/ac27/checks/combat/reach/README.md), [No Swing](src/main/java/ac27/checks/combat/noswing/README.md), [Click Rate](src/main/java/ac27/checks/combat/clickrate/README.md), [Click Variance](src/main/java/ac27/checks/combat/clickvariance/README.md) |
| Blocks | [FastBreak](src/main/java/ac27/checks/world/fastbreak/README.md), [FastPlace](src/main/java/ac27/checks/world/fastplace/README.md) |
| Protocol | [Timer](src/main/java/ac27/checks/protocol/timer/README.md), [Bad Packets](src/main/java/ac27/checks/protocol/badpackets/README.md) |

Each link shows how the check works and what it misses.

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

You need Java 17 or newer to start Gradle. It downloads Java 25 by itself if you don't have it.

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

## License

[MIT](LICENSE). 27AC needs [PacketEvents](https://github.com/retrooper/packetevents), a separate plugin licensed under GPL-3.0. It isn't included in the 27AC jar.

27AC is not affiliated with Mojang or Microsoft.
