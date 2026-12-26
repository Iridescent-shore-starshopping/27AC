# 27AC

A block puzzle game where you have to get from **A to B**. It is impossible without cheating, and an anticheat is watching.

### [▶ Play it in your browser](https://iridescent-shore-starshopping.github.io/27AC/)

**Think you can patch it? Send a PR.**

> Early days: one level, one cheat and a handful of deliberately weak checks.

| Key | Action |
|---|---|
| WASD, mouse | Move, look |
| Space | Jump, or fly up |
| Shift | Fly down |
| F | Fly cheat on/off |
| R | Restart |
| Esc | Pause |

## Run it yourself

You need [Node.js](https://nodejs.org) 22.12 or newer.

```
npm install && npm run dev
```

The page reloads by itself when you save a file.

## How it works

```
Player input + cheat
        | packets
        v
   Fake server ---> checks ---> OK / flag
```

The server runs inside the page. It only sees packets, and every packet may be a lie. A check gets the packet, what the server observed so far and a read-only map. It never sees which cheats are on.

| Folder | Contents |
|---|---|
| `src/core` | World, physics, packets, server and the Check API. No graphics. |
| `src/checks` | The anticheat: `movement`, `combat`, `blocks`, `network` |
| `src/examples` | A template check to copy |
| `src/cheats` | One file per cheat |
| `src/levels` | Map files |
| `src/game` | Rendering, input and HUD |
| `tests` | Tests for everything above |

## Write a check

1. Copy [`heightLimit.ts`](src/examples/heightLimit.ts) into a folder under `src/checks/`, and change `../core/` to `../../core/` in its imports.
2. Change the function name, the `id` and the rule.
3. Add a test like [`heightLimit.test.ts`](tests/examples/heightLimit.test.ts): legit play passes, the cheat is flagged.
4. Run `npm run check`.

The game finds your check by itself. There is no list to edit.

Each folder has one `starter...` check, and its comment lists known holes. Those are good places to begin. Attack and block-placing packets exist for tests, but the game cannot send them yet.

Some rules, most of them enforced by CI:

- Checks run in other people's browsers, so no network calls, no `eval` and no new dependencies.
- Checks are deterministic: no `Math.random` and no clocks. Count ticks instead.
- Compare positions with a small tolerance, never with `===`.
- Write your own code. We cannot accept code copied from GPL projects or from decompiled games.

## Disclaimer

27AC is a self-contained game. Its cheats only change its own simulated player and do nothing in any other game. It is not affiliated with Mojang or Microsoft.

## License

[MIT](LICENSE)
