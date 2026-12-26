# Record and replay

Play once, then test a check on it as often as you like without opening Minecraft.

```mermaid
flowchart LR
  A["/27ac record start"] --> B[Play] --> C["/27ac record stop"]
  C --> D[jsonl file] --> E[Replay in a test] --> F{Flagged?}
```

## Record

1. Start the [local test server](../README.md#local-test-server), join it and give yourself operator rights.
2. Type `/27ac record start my-name-for-it`, then stand still for 3 seconds. Checks ignore the first 3 seconds.
3. Play, then type `/27ac record stop`. The chat tells you which checks flagged you.
4. Find the file in `run/plugins/27AC/recordings/`.

A recording stops by itself after 5 minutes.

## Use it in a test

| What you recorded | Put it in | What happens |
|---|---|---|
| Normal play | `src/test/resources/recordings/honest/` | **Every** check is tested on it automatically, and none may flag it |
| Cheating | `src/test/resources/recordings/your-check/` | You test it in your check's test, as below |

```java
assertFalse(Replay.flags(FlyCheck.class, "fly/simulated").isEmpty());
```

Files with `simulated` in their name come from a script that sent packets to a real Paper server, not from a person playing.

## Privacy

- You can only record yourself. There is no way to record someone else.
- Recordings contain no names, UUIDs, IP addresses, chat or dates.
- Sideways position is counted from where you started, so your world location isn't in the file. Height is real.
- Your ping is included, because some checks need it.
