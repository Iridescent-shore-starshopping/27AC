# Bad Packets

A modified client sends values that the normal game never sends.

```mermaid
flowchart LR
  A[Packet arrives] --> B{Looking more than<br/>90 degrees up or down?}
  B -- Yes --> F[Flag]
  B -- No --> C{Hotbar slot<br/>outside 0 to 8?}
  C -- Yes --> F
  C -- No --> P[Pass]
```

**v0:** knows two impossible values.

## Known issues

- **Only two impossible values are known.** There are many more, such as contradicting actions in one tick. Each one can be its own small pull request.
- **Other mods might send odd values.** We don't know of any harmless mod that does this, but nobody has tested it widely.
