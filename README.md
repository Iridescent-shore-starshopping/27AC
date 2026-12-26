# 27AC

A block puzzle game where you have to get from **A to B**. It is impossible without cheating, and an anticheat is watching.

**Think you can patch it? Send a PR.**

> Early days: one level, one cheat and a handful of deliberately weak checks.

## Run it

You need a Java 21 (or newer) JDK. [Eclipse Temurin](https://adoptium.net) works.

```
./gradlew run
```

On Windows: `.\gradlew run`

| Key | Action |
|---|---|
| WASD, mouse | Move, look |
| Space | Jump, or fly up |
| Shift | Fly down |
| F | Fly cheat on/off |
| R | Restart |
| Esc | Free the mouse |

## How it works

```
Player input + cheat
        | packets
        v
   Fake server ---> checks ---> OK / flag
```

The server only sees packets, and every packet may be a lie. A check gets the packet, what the server observed so far and a read-only map. It never sees which cheats are on.

| Folder | Contents |
|---|---|
| `core/` | World, physics, packets, server and the Check API. No graphics. |
| `checks/` | The anticheat: `movement`, `combat`, `blocks`, `network` |
| `examples/` | A template check to copy |
| `cheats/` | One file per cheat |
| `levels/` | Map files |
| `game/` | Window, input and HUD |
| `tests/` | Tests for everything above |

## Write a check

1. Copy [`HeightLimit.java`](examples/src/main/java/ac27/examples/HeightLimit.java) into a folder under `checks/src/main/java/ac27/checks/`.
2. Change the package, the class name, the `id()` and the rule.
3. Add a test like [`HeightLimitTest.java`](tests/src/test/java/ac27/examples/HeightLimitTest.java): legit play passes, the cheat is flagged.
4. Run `./gradlew build`.

The game finds your check by itself. There is no list to edit.

Each folder has one `Starter...` check, and its comment lists known holes. Those are good places to begin. Attack and block-placing packets exist for tests, but the game cannot send them yet.

Please write your own code. We cannot accept code copied from GPL projects or from decompiled games.

## Disclaimer

27AC is a self-contained game. Its cheats only change its own simulated player and do nothing in any other game. It is not affiliated with Mojang or Microsoft.

## License

[MIT](LICENSE)
