# FastBreak

The player breaks blocks faster than their tool allows.

```mermaid
flowchart LR
  A[Player starts digging] --> B[Every tick: add the speed<br/>for this tool and effects]
  B --> C[Player says: finished]
  C --> D{At least 80%<br/>could be broken?}
  D -- Yes --> P[Pass]
  D -- No, twice --> F[Flag]
```

**v0:** flags two blocks in a row that broke much too fast.

## Known issues

- **Breaking up to 20% faster passes.** The server and the client can disagree a little, for example when landing. The allowance could be smaller.
- **Skipping the pause between blocks isn't checked.** The normal client waits a few ticks before it starts on the next block. Leaving out that pause makes mining faster and isn't caught.
- **Instant blocks aren't checked.** Claiming that a block breaks instantly when it shouldn't isn't looked at, because no finish packet follows.

Settings are in `config.yml` under `checks.fast-break`.
