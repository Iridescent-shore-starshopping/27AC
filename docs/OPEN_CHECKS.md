# New checks

These 26 checks are planned and not written yet. **Testing and fixing the [existing checks](../README.md#status-of-each-check) comes first**, because a false flag is worse than a missing check.

Scope depends on the data a check needs and on the risk of flagging honest players. Each name links to its full spec.

## Movement

| Check | Detects a player who… | Scope | Data | False-positive risk |
|---|---|---|---|---|
| [`jesus`](specs/3-new-checks.md#check-jesus) | walks on water or lava | small to medium | partly available | medium |
| [`step`](specs/3-new-checks.md#check-step) | climbs a full block without jumping | small to medium | available | low to medium |
| [`spider`](specs/3-new-checks.md#check-spider) | climbs plain walls | small to medium | available | low to medium |
| [`no-slow`](specs/3-new-checks.md#check-noslow) | keeps full speed while eating, blocking or drawing a bow | medium | available | medium to high |
| [`elytra-fly`](specs/3-new-checks.md#check-elytrafly) | gains height or speed on an elytra without rockets | large | missing | high |
| [`blink`](specs/3-new-checks.md#check-blink) | holds packets back, then appears somewhere else | large | partly available | very high |
| [`phase`](specs/3-new-checks.md#check-phase) | walks through solid blocks | medium to large | partly available | high |

## Combat

| Check | Detects a player who… | Scope | Data | False-positive risk |
|---|---|---|---|---|
| [`killaura-angle`](specs/3-new-checks.md#check-killaura-angle) | hits things they aren't looking at | small to medium | available | medium |
| [`killaura-multi-target`](specs/3-new-checks.md#check-killaura-multi-target) | hits several targets almost at once | small | available | low to medium |
| [`criticals`](specs/3-new-checks.md#check-criticals) | fakes tiny jumps to land critical hits | medium to large | missing | medium |
| [`auto-block`](specs/3-new-checks.md#check-autoblock) | attacks and blocks with a shield at the same time | medium | partly available | medium |
| [`autobow`](specs/3-new-checks.md#check-autobow) | shoots a bow faster than it can be drawn | medium | missing | low to medium |
| [`trigger-bot`](specs/3-new-checks.md#check-triggerbot) | hits at the very moment the crosshair touches a target | large | missing | very high |
| [`hit-through-walls`](specs/3-new-checks.md#check-hit-through-walls) | hits a target through solid blocks | large | missing | high |
| [`auto-totem`](specs/3-new-checks.md#check-autototem) | puts a new totem in their hand instantly after one is used | medium to large | missing | medium |

## Statistics

| Check | Detects a player who… | Scope | Data | False-positive risk |
|---|---|---|---|---|
| [`click-distribution`](specs/3-new-checks.md#check-click-distribution) | uses an autoclicker with artificial randomness | large | partly available | very high |
| [`aim-snap`](specs/3-new-checks.md#check-aim-snap) | turns to a target in one jump | medium | available | high |
| [`aim-sensitivity`](specs/3-new-checks.md#check-aim-sensitivity) | turns in steps that no mouse setting produces | large | available | high |
| [`aim-consistency`](specs/3-new-checks.md#check-aim-consistency) | aims with an error that is too constant | large | partly available | high |
| [`aim-acceleration`](specs/3-new-checks.md#check-aim-acceleration) | turns without speeding up or slowing down | large | available | high |

## Blocks

| Check | Detects a player who… | Scope | Data | False-positive risk |
|---|---|---|---|---|
| [`scaffold`](specs/3-new-checks.md#check-scaffold) | bridges with impossible timing or aim | large | partly available | high |
| [`place-reach`](specs/3-new-checks.md#check-place-reach) | places blocks from too far away | small | available | low |

## Inventory

| Check | Detects a player who… | Scope | Data | False-positive risk |
|---|---|---|---|---|
| [`chest-stealer`](specs/3-new-checks.md#check-cheststealer) | empties a chest faster than a person can | medium | partly available | medium to high |
| [`inventory-move`](specs/3-new-checks.md#check-inventory-move) | walks while clicking in an inventory | medium | partly available | medium |

## Traps

| Check | Detects a player who… | Scope | Data | False-positive risk |
|---|---|---|---|---|
| [`fake-player`](specs/3-new-checks.md#check-fake-player-trap) | attacks an invisible player that only a cheat can see | large | missing | medium |
| [`fake-ore`](specs/3-new-checks.md#check-fake-ore-trap) | digs towards ore that isn't really there | large | missing | high |

**Missing** or **partly available** data means that the core has to change first. Report what is missing in the issue before you start.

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
