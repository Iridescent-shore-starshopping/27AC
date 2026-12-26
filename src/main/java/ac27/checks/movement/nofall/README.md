# NoFall

The player avoids fall damage by claiming to stand on the ground in mid-air.

```mermaid
flowchart LR
  A[Player is falling] --> B{Fallen more than 3 blocks?}
  B -- No --> P[Pass]
  B -- Yes --> C{Client says<br/>on the ground?}
  C -- No --> P
  C -- Yes --> D{Does the server<br/>see any ground?}
  D -- Yes --> P
  D -- No, twice --> F[Flag]
```

**v0:** flags two false ground claims in one fall.

## Known issues

- **One false claim per fall passes.** A cheat that claims ground only once, right before landing, isn't caught.
- **Blocks that only the client sees can cause false flags.** With high ping, a player can land on a block that the server has already removed.
- **Claims close to the ground pass.** The server looks for ground up to half a block below the feet, so a false claim in the last half block looks honest.

Settings are in `config.yml` under `checks.no-fall`.
