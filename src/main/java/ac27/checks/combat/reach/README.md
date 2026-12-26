# Reach

The player hits from further away than the normal 3 blocks.

```mermaid
flowchart LR
  A[Player hits something] --> B[Look up where the target was<br/>during the last moments]
  B --> C[Shortest distance from the eyes<br/>to the target]
  C --> D{More than 3.3 blocks?}
  D -- No --> P[Pass]
  D -- Yes, twice --> F[Flag]
```

**v0:** allows for ping and always uses the shortest possible distance.

## Known issues

- **Small reach passes against moving targets.** Every place the target was in during the ping time counts, so a target that moves gives the cheater extra room. Tracking exactly what the client saw would be stricter.
- **High ping gives more room.** The time window grows with the ping. A player who fakes a high ping gets more allowance.
- **Weapons with their own reach are skipped.** Weapons such as spears bring their own attack range. Hits with them aren't measured.

Settings are in `config.yml` under `checks.reach`.
