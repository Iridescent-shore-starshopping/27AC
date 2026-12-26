# Level format

A level is a text file named `<id>.level`. Y is up, and the player starts facing -Z.

| Line | Meaning |
|---|---|
| `# text` | Comment |
| `name Gap too wide` | Title shown on screen |
| `spawn x y z` | Where the player's feet start; must come before any `fill` |
| `fill BLOCK x1 y1 z1 x2 y2 z2` | Fills a box, both corners included |

Blocks: `STONE`, `GOAL` (standing on it wins) and `AIR` (to cut holes).
