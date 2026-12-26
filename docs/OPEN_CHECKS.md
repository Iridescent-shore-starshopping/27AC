# Open checks

These 26 checks have no author yet. Write one, and your name goes on it. New here? Read [CONTRIBUTING.md](../CONTRIBUTING.md) first.

**One new check per GitHub account**, so that more people get a turn. After yours is merged you can still fix bugs and improve any check.

## Movement

| Check | Level | Catches a player who… | Start with |
|---|---|---|---|
| `jesus` | easy | walks on water or lava | `LIQUID_BELOW` without `LIQUID` or `GROUND` |
| `step` | easy | climbs full blocks without jumping | `ticksAgo`, `movement().stepHeight()` |
| `spider` | easy | climbs plain walls | `WALL` without `CLIMBABLE` |
| `no-slow` | medium | keeps full speed while eating, blocking or drawing a bow | `movement().usingItem()` |
| `elytra-fly` | hard | gains height or speed on an elytra without rockets | `movement().gliding()`; ignore `GLIDING` |
| `blink` | hard | holds packets back, then appears somewhere else | `receivedAtMillis`, `pingMillis`; ignore `LAG` |
| `phase` | medium | walks through solid blocks | `INSIDE_BLOCK`, `ticksAgo` |

## Combat

| Check | Level | Catches a player who… | Start with |
|---|---|---|---|
| `killaura-angle` | easy | hits things they aren't looking at | `Attack.angle` |
| `killaura-multi-target` | easy | hits several targets almost at once | `Attack.targetId` |
| `criticals` | medium | fakes tiny jumps to land critical hits | `Attack`, `ticksAgo` |
| `auto-block` | medium | attacks and blocks at the same time | `Attack`, `movement().usingItem()` |
| `autobow` | medium | shoots a bow faster than it can be drawn | `movement().usingItem()` |
| `trigger-bot` | hard | hits the instant the crosshair touches a target | `Attack`, `yaw`, `pitch` |
| `hit-through-walls` | waiting | hits through solid blocks | Needs core work first: line of sight at the time of the hit |
| `auto-totem` | waiting | puts a new totem in their hand instantly | Needs core work first: item changes in the hands |

## Statistics

| Check | Level | Catches a player who… | Start with |
|---|---|---|---|
| `click-distribution` | hard | clicks with artificial randomness | `Swing.leftClick` |
| `aim-snap` | medium | turns to a target in one jump | `yaw`, `pitch`, `Attack` |
| `aim-sensitivity` | hard | turns in steps that no mouse setting produces | `yaw`, `pitch` |
| `aim-consistency` | hard | aims with an error that is too constant | `Attack.angle` |
| `aim-acceleration` | hard | turns without speeding up or slowing down | `yaw`, `pitch` |

## Blocks and inventory

| Check | Level | Catches a player who… | Start with |
|---|---|---|---|
| `scaffold` | hard | bridges with impossible timing or aim | `BlockPlaced`, `pitch` |
| `place-reach` | easy | places blocks from too far away | `BlockPlaced.distance` and `reach` |
| `chest-stealer` | easy | empties a chest faster than a person can | `InventoryClick` |
| `inventory-move` | easy | walks while clicking in an inventory | `InventoryClick`, `ticksAgo` |

## Traps

| Check | Level | Catches a player who… | Start with |
|---|---|---|---|
| `fake-player` | waiting | attacks an invisible player that only a cheat can see | Needs core work first: fake entities |
| `fake-ore` | waiting | digs towards ore that isn't really there | Needs core work first: fake blocks |

**Waiting** means that 27AC doesn't collect the needed data yet. Please pick another one for now.

## Improve an existing check

These 11 starters are simple first versions. Each README lists known issues, and every one of them is a good pull request.

| Area | Starters |
|---|---|
| Movement | [Speed](../src/main/java/ac27/checks/movement/speed/README.md), [NoFall](../src/main/java/ac27/checks/movement/nofall/README.md), [Velocity](../src/main/java/ac27/checks/movement/velocity/README.md) |
| Combat | [Reach](../src/main/java/ac27/checks/combat/reach/README.md), [No Swing](../src/main/java/ac27/checks/combat/noswing/README.md), [Click Rate](../src/main/java/ac27/checks/combat/clickrate/README.md), [Click Variance](../src/main/java/ac27/checks/combat/clickvariance/README.md) |
| Blocks | [FastBreak](../src/main/java/ac27/checks/world/fastbreak/README.md), [FastPlace](../src/main/java/ac27/checks/world/fastplace/README.md) |
| Protocol | [Timer](../src/main/java/ac27/checks/protocol/timer/README.md), [Bad Packets](../src/main/java/ac27/checks/protocol/badpackets/README.md) |

## What a check can use

Your check gets every event for one player:

| Event | When |
|---|---|
| `ClientTick` | About 20 times per second: position, look direction, claimed ground state, arrival time |
| `Attack` | The player hit something: target, distance, normal reach, angle |
| `Swing` | The arm moved by a click or by digging |
| `BlockBroken` | Digging finished: how much could be broken in that time |
| `BlockPlaced` | A block was used on another one: distance, normal reach |
| `Knockback` | The server pushed the player: sent, arriving, arrived |
| `SlotChange` | Another hotbar slot |
| `InventoryClick` | A click in an open inventory |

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
| Game speed changed with `/tick` | `TICK_RATE` |
| Dead or asleep | `INACTIVE` |
| Unloaded chunk | `UNLOADED_CHUNK` |

Start with `if (player.isExempt()) return Verdict.ok();`. If your check looks at exactly one of these situations, use `isExemptIgnoring(...)`.
