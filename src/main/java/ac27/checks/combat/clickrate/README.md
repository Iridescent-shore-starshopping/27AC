# Click Rate

An autoclicker clicks faster than a person can.

```mermaid
flowchart LR
  A[Arm swing] --> B{Caused by digging?}
  B -- Yes --> P[Pass]
  B -- No --> C[Count clicks<br/>over 2 seconds]
  C --> D{More than 22<br/>per second?}
  D -- Yes --> F[Flag]
  D -- No --> P
```

**v0:** flags only rates that almost nobody reaches by hand.

## Known issues

- **Slow autoclickers pass.** Most autoclickers run at 10 to 16 clicks per second, which is under the limit. Click Variance and the open click-distribution check are meant for those.
- **Drag clicking can cause false flags.** Some people reach more than 22 clicks per second by dragging a finger over the mouse button. Server owners who allow that can raise the limit.
- **Clicks right after digging aren't counted.** For 8 ticks after digging, swings are ignored, because the client keeps swinging while the button is held.

Settings are in `config.yml` under `checks.click-rate`.
