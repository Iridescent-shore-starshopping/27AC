# Specs: test the existing checks in-game

**This comes first.** The checks have only seen a script, never a person playing. Finding out whether they flag honest players matters more than adding new ones.

How to test: start the [test server](../../README.md#local-test-server), [record](../RECORDING.md) each honest case, and look at `/27ac flags <player>` afterwards.

### Test in-game: Speed

**Detects:** a player who moves sideways faster than Minecraft allows.

**Current approach:** adds up the sideways movement of 20 client ticks and flags more than 10 blocks per second, or more if the speed attribute is higher than normal sprinting. [README](../../src/main/java/ac27/checks/movement/speed/README.md)

**Must not flag:** sprint-jumping in the open, under a two-block ceiling, down stairs and on ice; swimming; riptide; leaving a boat or horse; knockback; being pushed by a piston or a water current.

**Done when:** each case above was played with an unmodified 26.3 client and gave no flag; the recordings are in `recordings/honest/`; each false flag has its own issue; the status table in the main README is updated.

**Known limits:** anything between about 7 and 10 blocks per second passes.

**Scope:** small to medium. Needs no code. False-positive risk: high: a low ceiling and pistons are untested, and pistons have no exemption.

### Test in-game: NoFall

**Detects:** a player who avoids fall damage by claiming to be on the ground in mid-air.

**Current approach:** after a fall of more than 3 blocks, flags two ground claims while the server sees nothing to land on. [README](../../src/main/java/ac27/checks/movement/nofall/README.md)

**Must not flag:** landing on slabs, stairs, fences, shulker boxes, boats, scaffolding, slime, beds, hay and powder snow; landing in water; landing on a block that was just broken or placed; high ping.

**Done when:** each case above was played with an unmodified 26.3 client and gave no flag; the recordings are in `recordings/honest/`; each false flag has its own issue; the status table in the main README is updated.

**Known limits:** one false claim per fall passes.

**Scope:** small to medium. Needs no code. False-positive risk: medium: depends on the server and the client agreeing about blocks.

### Test in-game: Velocity

**Detects:** a player who ignores the knockback sent by the server.

**Current approach:** a ping before and after the knockback shows when it arrived. Flags when the player rises by less than 10% of it, twice in a row. [README](../../src/main/java/ac27/checks/movement/velocity/README.md)

**Must not flag:** hits while standing, jumping, falling, blocking with a shield, in a corner, under a ceiling, on a ladder, in water and in cobwebs; netherite armour; several hits in quick succession; high ping.

**Done when:** each case above was played with an unmodified 26.3 client and gave no flag; the recordings are in `recordings/honest/`; each false flag has its own issue; the status table in the main README is updated.

**Known limits:** partial and sideways knockback reduction passes.

**Scope:** small to medium. Needs no code. False-positive risk: high: only tested on one computer with almost no ping.

### Test in-game: Reach

**Detects:** a player who hits from further away than their normal reach.

**Current approach:** compares the shortest distance to any place the target was in during the ping time with the normal reach plus 0.3 blocks. Flags two hits in a row that are too long. [README](../../src/main/java/ac27/checks/combat/reach/README.md)

**Must not flag:** hits on running, jumping, falling, teleporting and riding targets; both players moving; high and changing ping on either side; large and small mobs.

**Done when:** each case above was played with an unmodified 26.3 client and gave no flag; the recordings are in `recordings/honest/`; each false flag has its own issue; the status table in the main README is updated.

**Known limits:** the allowance grows with ping and with a moving target.

**Scope:** small to medium. Needs no code. False-positive risk: high: only tested on a target that stood still, with almost no ping.

### Test in-game: No Swing

**Detects:** a player who hits without swinging their arm.

**Current approach:** flags three client ticks in a row that contain a hit but no swing packet. [README](../../src/main/java/ac27/checks/combat/noswing/README.md)

**Must not flag:** normal hits, fast clicking, hits while mining, sweeping hits, hits with every weapon type including maces and spears, and hits on boats, item frames and armour stands.

**Done when:** each case above was played with an unmodified 26.3 client and gave no flag; the recordings are in `recordings/honest/`; each false flag has its own issue; the status table in the main README is updated.

**Known limits:** one real swing resets the count, and spear stabs are not covered.

**Scope:** small to medium. Needs no code. False-positive risk: medium: the 26.3 swing packet is new and has not been seen from a real client here.

### Test in-game: Click Rate

**Detects:** an autoclicker that clicks faster than a person can.

**Current approach:** counts left clicks over two seconds and flags more than 22 per second on average. [README](../../src/main/java/ac27/checks/combat/clickrate/README.md)

**Must not flag:** normal clicking, jitter and butterfly clicking, holding the button to mine, and switching between mining and hitting.

**Done when:** each case above was played with an unmodified 26.3 client and gave no flag; the recordings are in `recordings/honest/`; each false flag has its own issue; the status table in the main README is updated.

**Known limits:** slow autoclickers pass, and drag clicking may be flagged.

**Scope:** small to medium. Needs no code. False-positive risk: medium: the limit is an estimate, not a measurement.

### Test in-game: Click Variance

**Detects:** an autoclicker with a rhythm that is too even.

**Current approach:** flags 60 clicks in a row whose gaps vary by less than 0.1 ticks. [README](../../src/main/java/ac27/checks/combat/clickvariance/README.md)

**Must not flag:** steady clicking by hand at 5, 10 and 20 clicks per second, especially at a speed close to one click every 1 or 2 ticks; low frame rates.

**Done when:** each case above was played with an unmodified 26.3 client and gave no flag; the recordings are in `recordings/honest/`; each false flag has its own issue; the status table in the main README is updated.

**Known limits:** random delays pass.

**Scope:** small to medium. Needs no code. False-positive risk: high: time is only known in steps of 50 ms, so steady hand clicking could look perfectly even.

### Test in-game: FastBreak

**Detects:** a player who breaks blocks faster than their tool allows.

**Current approach:** flags two blocks in a row that broke with less than 80% of the needed digging time. [README](../../src/main/java/ac27/checks/world/fastbreak/README.md)

**Must not flag:** every tool type with and without Efficiency; Haste, Mining Fatigue and Conduit Power; mining under water, in the air and on a ladder; changing tools during a dig; high ping.

**Done when:** each case above was played with an unmodified 26.3 client and gave no flag; the recordings are in `recordings/honest/`; each false flag has its own issue; the status table in the main README is updated.

**Known limits:** breaking up to 20% faster passes.

**Scope:** small to medium. Needs no code. False-positive risk: high: only iron on stone was measured on a real server.

### Test in-game: FastPlace

**Detects:** a player who places blocks faster than a person can click.

**Current approach:** flags more than 18 block uses within one second. [README](../../src/main/java/ac27/checks/world/fastplace/README.md)

**Must not flag:** holding the button, fast bridging, clicking doors and chests, and using both hands.

**Done when:** each case above was played with an unmodified 26.3 client and gave no flag; the recordings are in `recordings/honest/`; each false flag has its own issue; the status table in the main README is updated.

**Known limits:** moderate fast placing passes, and drag clicking may be flagged.

**Scope:** small to medium. Needs no code. False-positive risk: medium: the limit is an estimate, not a measurement.

### Test in-game: Timer

**Detects:** a player whose game runs faster than real time.

**Current approach:** adds up client ticks and flags when the client gets more than 1 second ahead. It may catch up on a stall of up to 5 seconds. [README](../../src/main/java/ac27/checks/protocol/timer/README.md)

**Must not flag:** lag spikes, Wi-Fi drops, alt-tabbing, moving the game window, a slow computer, joining, changing dimension, and a lagging server.

**Done when:** each case above was played with an unmodified 26.3 client and gave no flag; the recordings are in `recordings/honest/`; each false flag has its own issue; the status table in the main README is updated.

**Known limits:** a client can save up time, and small speedups take long to catch.

**Scope:** small to medium. Needs no code. False-positive risk: medium: real connections stall in ways the simulation did not.

### Test in-game: Bad Packets

**Detects:** a client that sends values the normal game never sends.

**Current approach:** flags a hotbar slot outside 0 to 8 and a look angle beyond 90 degrees up or down. [README](../../src/main/java/ac27/checks/protocol/badpackets/README.md)

**Must not flag:** normal play, teleports, riding, spectating another entity, and common client mods such as Fabric with performance mods.

**Done when:** each case above was played with an unmodified 26.3 client and gave no flag; the recordings are in `recordings/honest/`; each false flag has its own issue; the status table in the main README is updated.

**Known limits:** only two impossible values are known.

**Scope:** small to medium. Needs no code. False-positive risk: low: both values should be impossible for a normal client.

### Test in-game: Fly (demo)

**Detects:** a player who hovers or rises without a legitimate reason.

**Current approach:** flags a player in the air who falls less than 2 blocks in one second. [README](../../src/main/java/ac27/examples/fly/README.md)

**Must not flag:** jumping, falling, bubble columns, pistons, slime and honey, scaffolding, standing on boats and shulkers, elytra landings, Levitation, and high ping.

**Done when:** each case above was played with an unmodified 26.3 client and gave no flag; the recordings are in `recordings/honest/`; each false flag has its own issue; the status table in the main README is updated.

**Known limits:** short flights, slow falling and very low flying pass.

**Scope:** small to medium. Needs no code. False-positive risk: medium: pistons have no exemption.
