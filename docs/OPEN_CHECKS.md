# Open checks

These checks have no author yet. Write one, and your name goes on it.

**One new check per GitHub account**, so that more people get a turn. After yours is merged you can still fix bugs and improve any check.

## Add a check in 4 steps

1. Pick an open check from the table below.
2. Copy [`FlyCheck.java`](../src/main/java/ac27/examples/FlyCheck.java) to `src/main/java/ac27/checks/movement/YourCheck.java`. Change the package and set your name in `@CheckInfo`. 27AC finds the check by itself, so there is no list to edit.
3. Copy [`FlyCheckTest.java`](../src/test/java/ac27/examples/FlyCheckTest.java) to `src/test/java/ac27/checks/movement/YourCheckTest.java`. Test at least one honest player who isn't flagged and one cheater who is. You can also [replay a recording](RECORDING.md).
4. Run `./gradlew build`, then open a pull request.

A check only flags. It never kicks, bans or moves a player.

## Movement checks

**Starter planned** means the maintainers are writing a first simple version. Please pick an open one instead; you can improve the starters once they are in.

| Check | Status | Catches a player who… | Start with |
|---|---|---|---|
| `speed` | starter planned | moves sideways faster than possible | `ticksAgo`, `movement().speedAttribute()` |
| `no-fall` | starter planned | claims to be on the ground while falling, to avoid damage | `claimsOnGround`, `GROUND` |
| `velocity` | starter planned | ignores knockback | the `Knockback` event, `pingMillis`; ignore `LAUNCH` |
| `jesus` | open | walks on water or lava | `LIQUID_BELOW` without `LIQUID` or `GROUND` |
| `step` | open | climbs full blocks without jumping | `ticksAgo`, `movement().stepHeight()` |
| `spider` | open | climbs plain walls | `WALL` without `CLIMBABLE` |
| `no-slow` | open | keeps full speed while eating, blocking or drawing a bow | `movement().usingItem()` |
| `elytra-fly` | open | gains height or speed on an elytra without rockets | `movement().gliding()`; ignore `GLIDING` |
| `blink` | open | holds packets back, then appears somewhere else | `receivedAtMillis`, `pingMillis`; ignore `LAG` |
| `phase` | open | walks through solid blocks | `INSIDE_BLOCK`, `ticksAgo` |

## What a check can use

Your check gets every event for one player:

- `ClientTick`: position, claimed ground state and arrival time, about 20 times per second
- `Knockback`: the server pushed the player

`PlayerData` tells you the rest:

- `ticksAgo(n)`: earlier ticks, up to 2 seconds back
- `surroundings()`: what the player touches, see [`Contact`](../src/main/java/ac27/core/Contact.java)
- `movement()`: sprinting, sneaking, using an item, ping and more, see [`Movement`](../src/main/java/ac27/core/Movement.java)
- `isExempt()`: whether there's a legitimate reason for strange movement

## Settings

Put `@Setting` on a field and server owners can change it in `config.yml`. The value in the code is the default.

```java
@Setting("Players who fall less than this many blocks are flagged.")
private double minDrop = 2.0;
```

## Shared exemptions

27AC tracks these for you, so no check has to handle them itself:

| Reason | Exemption |
|---|---|
| Lag | `LAG` |
| Join, teleport, respawn | `TELEPORT` |
| Knockback, explosions | `LAUNCH` |
| Ice | `ICE` |
| Slime blocks, beds | `SLIME` |
| Vehicles | `VEHICLE` |
| Potion effects | `FALL_EFFECT`, `SPEED_EFFECT` |
| Elytra, riptide | `GLIDING` |
| Creative or allowed flight | `FLIGHT_ALLOWED` |
| Unusual gravity, jump strength or size | `ATTRIBUTE` |
| Dead or asleep | `INACTIVE` |
| Unloaded chunk | `UNLOADED_CHUNK` |

Start with `if (player.isExempt()) return Verdict.ok();`. If your check looks at exactly one of these situations, use `isExemptIgnoring(...)`.
