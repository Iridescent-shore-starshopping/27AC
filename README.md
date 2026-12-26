# 27AC

A community-built anticheat plugin for Paper servers. The checks are written by contributors.

> **Status: early setup.** The plugin loads, but it doesn't detect anything yet.

```mermaid
flowchart LR
    client --> packets --> PacketEvents --> events[normalized events] --> checks --> flag --> alert[staff alert]
    events --> recorder --> replay[replay tests]
```

27AC only alerts staff. It never kicks or bans on its own.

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

## License

[GPL-3.0](LICENSE). 27AC is not affiliated with Mojang or Microsoft.
