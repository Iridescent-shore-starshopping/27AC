# Specs: new checks

These 26 checks don't exist yet. [Testing the existing checks](1-test-in-game.md) comes first. **Scope** says how much work a check is, based on the data it needs and how easily it could flag honest players.

## Movement

### Check: Jesus

**Detects:** a player who walks on water or lava.

**Signal:** the player stays at the same height for many ticks with `LIQUID_BELOW`, and without `LIQUID` or `GROUND`.

**Must not flag:** swimming, jumping out of water, lily pads, ice and Frost Walker, boats, striders, standing on a block at the waterline, bubble columns, teleports, Levitation and lag.

**Done when:** one test flags walking on water; tests pass for the honest cases above; the README lists known issues; tried in-game or marked untested.

**Known limits:** `LIQUID` counts the whole block. The water surface is slightly below the top of its block, so a player who stands exactly on the surface counts as inside the liquid and this signal misses them.

**Scope:** small to medium. Data: available for walking above the block. Missing for standing exactly on the surface: the height of the liquid. If something is missing, report it before changing core. False-positive risk: medium.

### Check: Step

**Detects:** a player who climbs a full block without jumping.

**Signal:** in a single movement, the player goes from ground to ground and rises more than `movement().stepHeight()`.

**Must not flag:** normal jumps, stairs and slabs, a raised step-height attribute, slime and bed bounces, teleports, vehicles, Levitation, pistons and lag.

**Done when:** one test flags a full-block step; tests pass for the honest cases above; the README lists known issues; tried in-game or marked untested.

**Known limits:** a step split across several packets may not be caught.

**Scope:** small to medium. Data: available, except for pistons, which have no exemption. If something is missing, report it before changing core. False-positive risk: low to medium.

### Check: Spider

**Detects:** a player who climbs plain walls.

**Signal:** the player keeps rising beside a `WALL` for longer than a jump allows, without `CLIMBABLE`, `LIQUID` or `GROUND`.

**Must not flag:** jumping next to a wall, ladders, vines, scaffolding, trapdoors above ladders, bubble columns, slime bounces, knockback against a wall, pistons, Levitation and Jump Boost.

**Done when:** one test flags climbing a five-block wall; tests pass for the honest cases above; the README lists known issues; tried in-game or marked untested.

**Known limits:** the `fly` check may flag the same player. Climbing in short hops may pass.

**Scope:** small to medium. Data: available, except for pistons, which have no exemption. If something is missing, report it before changing core. False-positive risk: low to medium.

### Check: NoSlow

**Detects:** a player who keeps full speed while eating, blocking or drawing a bow.

**Signal:** `movement().usingItem()` is true for many ticks while the player moves as fast as without an item.

**Must not flag:** the first ticks of using an item, letting go of it, ice, knockback, jumping into the use, Speed effects, items that do not slow the player down, and high ping.

**Done when:** one test flags sprinting speed while eating for two seconds; tests pass for the honest cases above; the README lists known issues; tried in-game or marked untested.

**Known limits:** the server learns about the item with a delay, so short uses are not judged.

**Scope:** medium. Data: available. Which item is used is missing, so items that do not slow the player down need a look first. If something is missing, report it before changing core. False-positive risk: medium to high.

### Check: ElytraFly

**Detects:** a player who gains height or speed on an elytra without rockets.

**Signal:** while `movement().gliding()`, the player gains more height or speed than a dive can give. Ignore the `GLIDING` exemption.

**Must not flag:** firework rockets, diving and pulling up, riptide, wind charges, explosions, taking off, landing and lag.

**Done when:** one test flags steady climbing without rockets; tests pass for the honest cases above; the README lists known issues; tried in-game or marked untested.

**Known limits:** a cheat that stays just within normal gliding passes.

**Scope:** large. Data: missing: firework rockets and their timing. If something is missing, report it before changing core. False-positive risk: high.

### Check: Blink

**Detects:** a player who holds packets back, then appears somewhere else.

**Signal:** a gap in `receivedAtMillis`, then many ticks at once that cover a long distance, again and again, while the ping stays normal. Ignore the `LAG` exemption.

**Must not flag:** real lag spikes, Wi-Fi drops, a frozen game, a loading screen, and a lagging server.

**Done when:** one test flags repeated gaps with a normal ping; tests pass for the honest cases above; the README lists known issues; tried in-game or marked untested.

**Known limits:** one gap looks exactly like a lag spike, so only a pattern can be flagged.

**Scope:** large. Data: partly available. Missing: whether ping replies kept arriving during the gap. If something is missing, report it before changing core. False-positive risk: very high.

### Check: Phase

**Detects:** a player who walks through solid blocks.

**Signal:** the player moves through `INSIDE_BLOCK` and comes out on the other side.

**Must not flag:** sand or gravel falling on the player, pistons, closing doors and trapdoors, blocks placed into the player, sleeping, swimming through gaps, ender pearls, chorus fruit and high ping.

**Done when:** one test flags walking through a wall; tests pass for the honest cases above; the README lists known issues; tried in-game or marked untested.

**Known limits:** a fast move that jumps over a thin wall in one tick is not seen.

**Scope:** medium to large. Data: partly available. Missing: the path between two ticks and recent block changes. If something is missing, report it before changing core. False-positive risk: high.

## Combat

### Check: KillAura angle

**Detects:** a player who hits things they aren't looking at.

**Signal:** `Attack.angle` is far too large, several times in a row.

**Must not flag:** aiming at the target's feet or head, hitting from very close, fast turning, fast targets, large mobs, and high ping.

**Done when:** one test flags hits on a target behind the player; tests pass for the honest cases above; the README lists known issues; tried in-game or marked untested.

**Known limits:** the angle is measured to the nearest point of the target, usually at eye height. Aiming at the feet of a target 1.5 blocks away already gives about 45 degrees.

**Scope:** small to medium. Data: available. An unknown angle is reported as 0. If something is missing, report it before changing core. False-positive risk: medium: the limit must be wide.

### Check: KillAura multi-target

**Detects:** a player who hits several targets almost at once.

**Signal:** `Attack.targetId` changes between hits within the same client tick, or on almost every tick.

**Must not flag:** sweeping hits, crowded mob farms, targets that stand inside each other, very fast clicking while turning, and a burst of packets after lag.

**Done when:** one test flags hits on three targets in one tick; tests pass for the honest cases above; the README lists known issues; tried in-game or marked untested.

**Known limits:** a cheat that switches targets slowly passes.

**Scope:** small. Data: available. Confirm with a real client that it never hits two targets in one tick. If something is missing, report it before changing core. False-positive risk: low to medium.

### Check: Criticals

**Detects:** a player who fakes tiny jumps to land critical hits.

**Signal:** small position changes right around each hit that no real jump makes.

**Must not flag:** real jumps, falling, hitting on stairs, slabs and snow layers, knockback during a fight, and lag.

**Done when:** one test flags fake hops before hits; tests pass for the honest cases above; the README lists known issues; tried in-game or marked untested.

**Known limits:** a cheat that really jumps passes.

**Scope:** medium to large. Data: missing. Checks see one position per client tick, so a hop within a tick is lost. If something is missing, report it before changing core. False-positive risk: medium.

### Check: AutoBlock

**Detects:** a player who attacks and blocks with a shield at the same time.

**Signal:** an `Attack` while `movement().usingItem()` is true, many times in a row.

**Must not flag:** lowering the shield just before a hit, eating or drawing a bow and then hitting, high ping, and a use state that reaches the server late.

**Done when:** one test flags repeated hits while blocking; tests pass for the honest cases above; the README lists known issues; tried in-game or marked untested.

**Known limits:** the order within a tick is not certain.

**Scope:** medium. Data: partly available. Missing: which item is used. If something is missing, report it before changing core. False-positive risk: medium.

### Check: AutoBow

**Detects:** a player who shoots a bow faster than it can be drawn.

**Signal:** `movement().usingItem()` is on for fewer ticks than the strength of the shot needs.

**Must not flag:** short, weak shots; crossbows; Quick Charge; tridents; eating; and high ping.

**Done when:** one test flags full-strength shots without the drawing time; tests pass for the honest cases above; the README lists known issues; tried in-game or marked untested.

**Known limits:** Paper may already work out the strength from its own timing. Check this first, because the cheat may not work at all.

**Scope:** medium. Data: missing: the shot, its strength and the item. If something is missing, report it before changing core. False-positive risk: low to medium.

### Check: TriggerBot

**Detects:** a player who hits at the very moment the crosshair touches a target.

**Signal:** the time between the crosshair reaching a target and the hit is always almost zero.

**Must not flag:** good reactions, holding the crosshair in place while a target walks into it, fast clicking, and high ping.

**Done when:** one test flags hits that always come within one tick; tests pass for the honest cases above; the README lists known issues; tried in-game or marked untested.

**Known limits:** a cheat that adds a random delay passes.

**Scope:** large. Data: missing: where targets are between hits. If something is missing, report it before changing core. False-positive risk: very high.

### Check: Hit through walls

**Detects:** a player who hits a target through solid blocks.

**Signal:** a solid block lies between the attacker's eyes and every visible part of the target at the time of the hit.

**Must not flag:** hits around corners, through fences, bars and open doors, past slabs and stairs, on moving targets, and with high ping.

**Done when:** one test flags hits through a full wall; tests pass for the honest cases above; the README lists known issues; tried in-game or marked untested.

**Known limits:** hits through small gaps are not judged.

**Scope:** large. Data: missing: line of sight at the time of the hit. If something is missing, report it before changing core. False-positive risk: high.

### Check: AutoTotem

**Detects:** a player who puts a new totem in their hand instantly after one is used.

**Signal:** the time between a totem breaking and a new one in the hand is too short, again and again.

**Must not flag:** the swap key, a prepared hotbar slot, a second totem already in the other hand, and high ping.

**Done when:** one test flags repeated instant swaps; tests pass for the honest cases above; the README lists known issues; tried in-game or marked untested.

**Known limits:** a cheat that adds a delay passes.

**Scope:** medium to large. Data: missing: totem use and item changes in the hands. If something is missing, report it before changing core. False-positive risk: medium.

## Statistics

### Check: Click distribution

**Detects:** a player who uses an autoclicker with artificial randomness.

**Signal:** the gaps between clicks (`Swing.leftClick`) have a shape that people do not produce, over several hundred clicks.

**Must not flag:** every honest clicking style, tiredness, breaks, and low frame rates.

**Done when:** one test flags a recorded or simulated autoclicker with random delays; tests pass for the honest cases above; the README lists known issues; tried in-game or marked untested.

**Known limits:** time is only known in steps of 50 ms, which hides much of the shape.

**Scope:** large. Data: partly available. Missing: the arrival time of each click, and honest recordings from many people. If something is missing, report it before changing core. False-positive risk: very high.

### Check: Aim snap

**Detects:** a player who turns to a target in one jump.

**Signal:** a very large turn within one tick that ends exactly on a target, followed by a hit, again and again.

**Must not flag:** flick shots, high mouse sensitivity, teleports that turn the player, leaving vehicles, and lag.

**Done when:** one test flags repeated large turns that end exactly on the target; tests pass for the honest cases above; the README lists known issues; tried in-game or marked untested.

**Known limits:** a cheat that turns smoothly passes.

**Scope:** medium. Data: available (`yaw`, `pitch`, `Attack.angle`), but the angle is not measured to where people aim. If something is missing, report it before changing core. False-positive risk: high.

### Check: Aim sensitivity

**Detects:** a player who turns in steps that no mouse setting produces.

**Signal:** a normal client turns in multiples of a step that depends on the mouse sensitivity. Look for turns without a common step.

**Must not flag:** every sensitivity, the spyglass, cinematic camera, controllers, touch input, teleports and riding.

**Done when:** one test flags turns without a common step over many ticks; tests pass for the honest cases above; the README lists known issues; tried in-game or marked untested.

**Known limits:** needs many turns, and rounding makes small steps unreliable.

**Scope:** large. Data: available (`yaw`, `pitch`). Honest recordings at many sensitivities are missing. If something is missing, report it before changing core. False-positive risk: high.

### Check: Aim consistency

**Detects:** a player who aims with an error that is too constant.

**Signal:** `Attack.angle` barely changes over many hits, although both players move.

**Must not flag:** standing still, a target that stands still, mob farms, and very good players.

**Done when:** one test flags a constant error against a moving target; tests pass for the honest cases above; the README lists known issues; tried in-game or marked untested.

**Known limits:** a cheat with random error passes.

**Scope:** large. Data: partly available. Missing: how the target moved, and an angle to the middle of the target. If something is missing, report it before changing core. False-positive risk: high.

### Check: Aim acceleration

**Detects:** a player who turns without speeding up or slowing down.

**Signal:** the turning speed stays the same over many ticks and then stops at once.

**Must not flag:** slow steady turning, controllers, cinematic camera, riding, and mouse movement at a low frame rate.

**Done when:** one test flags repeated turns at a constant speed; tests pass for the honest cases above; the README lists known issues; tried in-game or marked untested.

**Known limits:** a cheat that copies human movement passes.

**Scope:** large. Data: available (`yaw`, `pitch`). Honest recordings are missing. If something is missing, report it before changing core. False-positive risk: high.

## Blocks

### Check: Scaffold

**Detects:** a player who bridges with impossible timing or aim.

**Signal:** `BlockPlaced` under the player while they look somewhere else, or with timing that is too even.

**Must not flag:** every honest bridging technique, sneaking at an edge, building towers, and high ping.

**Done when:** one test flags blocks placed under the player while looking up; tests pass for the honest cases above; the README lists known issues; tried in-game or marked untested.

**Known limits:** a cheat that copies the right look passes.

**Scope:** large. Data: partly available. Missing: the position and the side of the clicked block. If something is missing, report it before changing core. False-positive risk: high.

### Check: Place reach

**Detects:** a player who places blocks from too far away.

**Signal:** `BlockPlaced.distance` is larger than `reach` plus a small allowance, several times in a row.

**Must not flag:** placing at full reach while moving, falling or flying, a raised reach attribute, teleports, and high ping.

**Done when:** one test flags placing from 6 blocks away; tests pass for the honest cases above; the README lists known issues; tried in-game or marked untested.

**Known limits:** clicks on doors and chests with a block in hand count as well.

**Scope:** small. Data: available. Paper may already refuse far clicks, so check first what still gets through. If something is missing, report it before changing core. False-positive risk: low.

## Inventory

### Check: ChestStealer

**Detects:** a player who empties a chest faster than a person can.

**Signal:** too many `InventoryClick` events with `ownInventory` false within a short time.

**Must not flag:** shift-clicking, dragging, double-clicking, dropping stacks with a key, fast sorting, client sorting mods, and plugin menus.

**Done when:** one test flags 20 clicks within one second; tests pass for the honest cases above; the README lists known issues; tried in-game or marked untested.

**Known limits:** a slow stealer passes. Sorting mods can look the same.

**Scope:** medium. Data: partly available. Missing: the slot, the kind of click, and when the chest was opened. If something is missing, report it before changing core. False-positive risk: medium to high.

### Check: Inventory move

**Detects:** a player who walks while clicking in an inventory.

**Signal:** the player keeps a steady walking speed for many ticks around several `InventoryClick` events.

**Must not flag:** sliding on ice, being pushed by water, pistons or other players, knockback, falling, riding, momentum just after opening an inventory, and lag.

**Done when:** one test flags walking at a steady speed while clicking; tests pass for the honest cases above; the README lists known issues; tried in-game or marked untested.

**Known limits:** some client mods allow this on purpose. Server owners may not see it as cheating.

**Scope:** medium. Data: partly available. Missing: when an inventory is open, and pressed movement keys. If something is missing, report it before changing core. False-positive risk: medium.

## Traps

### Check: Fake player trap

**Detects:** a player who attacks an invisible player that only a cheat can see.

**Signal:** the player hits an entity that only they receive and that a person cannot see.

**Must not flag:** normal fighting, wide swings, spectators, minimap and entity-radar mods, and other plugins that use fake entities.

**Done when:** one test flags hits on the fake player; tests pass for the honest cases above; the README lists known issues; tried in-game or marked untested.

**Known limits:** a cheat can learn to ignore it.

**Scope:** large. Data: missing: fake entities that are sent to one player. If something is missing, report it before changing core. False-positive risk: medium.

### Check: Fake ore trap

**Detects:** a player who digs towards ore that isn't really there.

**Signal:** the player digs straight to fake ore that is fully hidden inside stone.

**Must not flag:** normal strip mining, caves, chance finds, and Paper's own anti-xray.

**Done when:** one test flags digging straight to several fake ores; tests pass for the honest cases above; the README lists known issues; tried in-game or marked untested.

**Known limits:** needs many samples. One find means nothing.

**Scope:** large. Data: missing: fake blocks. It must also be decided how this works together with Paper's anti-xray. If something is missing, report it before changing core. False-positive risk: high.
