# Speed

The player runs faster than Minecraft allows.

```mermaid
flowchart LR
  A[Every client tick] --> B[Add up sideways movement<br/>over one second]
  B --> C{Exempt?<br/>ice, potion, vehicle, knockback}
  C -- Yes --> P[Pass]
  C -- No --> D{More than 10 blocks?}
  D -- Yes --> F[Flag]
  D -- No --> P
```

**v0:** flags only clearly impossible speeds. Sprint-jumping is about 7 blocks per second, the limit is 10.

## Known issues

- **Small speed boosts pass.** Anything between about 7 and 10 blocks per second is allowed, even when the player is only walking or sneaking.
- **Speed potions turn the check off.** Players with Speed, Slowness or Dolphin's Grace are exempt. The allowed speed could be calculated from the effect instead.
- **Jumping under a low ceiling is untested.** Sprint-jumping in a two-block-high tunnel is much faster than in the open. We need an honest recording of it to know that it isn't flagged.

Settings are in `config.yml` under `checks.speed`.
