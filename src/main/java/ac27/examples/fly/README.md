# Fly (demo)

The player hovers or rises with no legitimate reason.

```mermaid
flowchart LR
  A[Player is in the air] --> B{Exempt?<br/>elytra, creative, knockback}
  B -- Yes --> P[Pass]
  B -- No --> C{Fell at least 2 blocks<br/>in one second?}
  C -- Yes --> P
  C -- No --> F[Flag]
```

**v0:** is the template for new checks and is crude on purpose.

## Known issues

- **Short flights pass.** Flying for less than a second at a time isn't caught.
- **Slow falling passes.** Falling slowly, but faster than 2 blocks per second, isn't caught.
- **Flying low passes.** Flying within half a block of the ground looks like standing on it.
- **Flying right after a hit passes.** After knockback, a player is exempt until they land, for at most 5 seconds.

Settings are in `config.yml` under `checks.fly`.
