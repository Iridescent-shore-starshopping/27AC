# 27AC

A community-built anticheat plugin for Paper servers. The checks are written by contributors.

> **Status: early.** One crude demo check works: [`fly`](src/main/java/ac27/examples/FlyCheck.java) alerts staff when a player hovers or rises for no reason. You can also [record yourself and replay it as a test](docs/RECORDING.md).

**Want your name on a check?** [See the open movement checks](docs/OPEN_CHECKS.md).

```mermaid
flowchart LR
    client --> packets --> PacketEvents --> events[normalized events] --> checks --> flag --> alert[staff alert]
    events --> recorder --> replay[replay tests]
```

27AC only alerts staff, in chat and in the console. It never kicks or bans on its own. Operators see alerts by default; the permission is `27ac.alerts`.

Every check can be turned off or adjusted in `plugins/27AC/config.yml`. `/27ac reload` applies your changes.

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
