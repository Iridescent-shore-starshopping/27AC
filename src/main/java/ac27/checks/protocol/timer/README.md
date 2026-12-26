# Timer

The player's whole game runs too fast, so they move, eat and hit faster.

```mermaid
flowchart LR
  A[Every client tick] --> B[Game time: +50 ms]
  B --> C[Compare with real time]
  C --> D{More than 1 second<br/>ahead?}
  D -- Yes --> F[Flag]
  D -- No --> P[Pass]
```

**v0:** allows a client to catch up after a connection stall.

## Known issues

- **Saving up time passes.** A client can run slowly for up to 5 seconds and then use that time to run faster.
- **Small speedups take long to catch.** A game that is 1% too fast needs 100 seconds to get one second ahead.
- **Slow games aren't flagged.** Running the game too slowly can also be an advantage, for example in mid-air. The check only looks at fast ones.

Settings are in `config.yml` under `checks.timer`.
