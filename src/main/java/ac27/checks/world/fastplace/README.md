# FastPlace

The player places blocks faster than a person can click.

```mermaid
flowchart LR
  A[Player uses a block<br/>on another block] --> B[Count over one second]
  B --> C{More than 18?}
  C -- Yes --> F[Flag]
  C -- No --> P[Pass]
```

**v0:** flags only rates that almost nobody reaches by hand. Holding the button places 5 per second.

## Known issues

- **Moderate fast placing passes.** Removing the delay while the button is held can give 10 to 18 blocks per second, which is allowed because fast clicking can do that too.
- **Clicks that place nothing are counted.** Holding a block and clicking a door or a chest counts as placing.
- **Drag clicking can cause false flags.** Some bridge builders click more than 18 times per second by dragging a finger over the button.

Settings are in `config.yml` under `checks.fast-place`.
