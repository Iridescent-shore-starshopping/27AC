# Velocity (anti-knockback)

Some clients ignore the server's knockback.

```mermaid
flowchart LR
  A[Player hit] --> B[Ping + knockback + ping]
  B --> C[Client replies: received]
  C --> D{Did they move up<br/>as expected?}
  D -- No, twice --> F[Flag]
  D -- Yes --> P[Pass]
```

**v0:** flags only when the upward part of the knockback is almost fully ignored, twice in a row.

## Known issues

- **Delaying replies can postpone knockback.** A client that holds back its ping replies and movement packets is not judged until it answers. One that never answers is never judged.
- **Taking only part of the knockback passes.** A cheat that takes 80%, or even 15%, isn't caught. Only less than 10% is flagged.
- **Sideways knockback isn't checked.** Players can partly cancel sideways knockback by walking against it, so v0 only looks at the upward part.
- **Walls, water and cobwebs need real recordings.** Water, cobwebs, ladders and low ceilings are skipped, but this has only been tested in code. Knockback resistance should be fine because the server lowers the knockback before sending it, but nobody has confirmed that in-game.

Settings are in `config.yml` under `checks.velocity`.
