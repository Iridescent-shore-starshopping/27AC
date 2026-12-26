# No Swing

The player hits without moving their arm, so others can't see the attack.

```mermaid
flowchart LR
  A[Player hits something] --> B{Arm swing<br/>in the same tick?}
  B -- Yes --> P[Pass]
  B -- No, 3 times --> F[Flag]
```

**v0:** flags three hits in a row without a swing. Minecraft 26.3 sends the swing as a new "punch" packet.

## Known issues

- **Swinging sometimes passes.** One real swing resets the count, so a cheat that swings on every third hit isn't caught.
- **Spear stabs aren't covered.** Stabbing uses a different packet than a normal hit. The check doesn't look at it.

Settings are in `config.yml` under `checks.no-swing`.
