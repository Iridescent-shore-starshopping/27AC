# Specs: improve the existing checks

Each known issue of the [existing checks](../../README.md#status-of-each-check) as a spec. Possible false flags come before missed cheats.

## Speed

How it works now: [README](../../src/main/java/ac27/checks/movement/speed/README.md)

### Speed: small speed boosts pass

**Detects:** a player who is only slightly too fast, or who walks or sneaks at sprinting speed.

**Current approach:** one limit of 10 blocks per second for everyone. `movement()` already says whether the player sprints or sneaks.

**Must not flag:** sprint-jumping, stopping a sprint, going downstairs, low ceilings, ice, knockback, and a sprint state that reaches the server late.

**Done when:** one test flags walking at 9 blocks per second and fails without the change; honest tests pass for the cases above; the check's README is updated; tried in-game or marked untested.

**Known limits:** the server learns about sprinting with a delay.

**Scope:** medium. Data: available. False-positive risk: high, because a tighter limit needs honest recordings first.

### Speed: speed potions turn the check off

**Detects:** a player who is too fast while they have Speed or Slowness.

**Current approach:** players with `SPEED_EFFECT` are exempt. `movement().speedAttribute()` already includes the Speed effect.

**Must not flag:** every Speed level, an effect that starts or ends, sprint-jumping with Speed, beacons, and Dolphin's Grace.

**Done when:** one test flags twice the normal speed with Speed II and fails without the change; honest tests pass for the cases above; the check's README is updated; tried in-game or marked untested.

**Known limits:** `SPEED_EFFECT` also covers Dolphin's Grace, which is not in the attribute.

**Scope:** medium. Data: partly missing, because a check cannot tell Speed from Dolphin's Grace. Report this before changing core. False-positive risk: medium.

### Speed: jumping under a low ceiling is untested

**Detects:** nothing new. This is a possible false flag.

**Current approach:** the limit of 10 blocks per second was chosen for open ground. Sprint-jumping under a two-block ceiling is much faster, and more so on ice.

**Must not flag:** sprint-jumping through a two-block tunnel, with and without ice, trapdoors and slabs.

**Done when:** one test replays an honest recording of it without a flag and fails without the change; honest tests pass for the cases above; the check's README is updated; tried in-game or marked untested.

**Known limits:** only the settings that were recorded are covered.

**Scope:** small. Data: `CEILING` is available. Needs a real recording. False-positive risk: high until it is measured.

## NoFall

How it works now: [README](../../src/main/java/ac27/checks/movement/nofall/README.md)

### NoFall: one false claim per fall passes

**Detects:** a player who claims ground only once, just before landing.

**Current approach:** two claims in one fall are needed for a flag.

**Must not flag:** landing on a block that was just removed, block edges, high ping, and server lag.

**Done when:** one test flags one false claim in each of several falls in a row and fails without the change; honest tests pass for the cases above; the check's README is updated; tried in-game or marked untested.

**Known limits:** a player who does it only once stays unnoticed.

**Scope:** small to medium. Data: available. False-positive risk: medium. Counting over several falls is safer than flagging one claim.

### NoFall: blocks that only the client sees can cause false flags

**Detects:** nothing new. This is a possible false flag.

**Current approach:** surroundings come from the server's world at the time the packet is handled, not from what the client saw.

**Must not flag:** landing on a block that someone just broke, on a block the player just placed, or on a moving piston, with a ping of 200 ms or more.

**Done when:** one test replays a landing on a removed block without a flag and fails without the change; honest tests pass for the cases above; the check's README is updated; tried in-game or marked untested.

**Known limits:** none known.

**Scope:** large. Data: missing. The core does not remember recent block changes. False-positive risk: this is one.

### NoFall: claims close to the ground pass

**Detects:** a player who claims ground in the last half block of a fall.

**Current approach:** `GROUND` means something to stand on at most half a block below the feet.

**Must not flag:** every normal landing, including slabs, stairs, carpets and snow layers.

**Done when:** one test flags a claim 0.4 blocks above the ground after a long fall and fails without the change; honest tests pass for the cases above; the check's README is updated; tried in-game or marked untested.

**Known limits:** the client and the server round positions differently.

**Scope:** large. Data: missing, because the exact distance to the ground is not available. False-positive risk: high.

## Velocity

How it works now: [README](../../src/main/java/ac27/checks/movement/velocity/README.md)

### Velocity: delaying replies can postpone knockback

**Detects:** a player who holds back ping replies and movement to avoid knockback.

**Current approach:** knockback is judged only after the client answers the pings. `SENT` is available but unused.

**Must not flag:** high or unstable ping, lag spikes, and a frozen game or a loading screen.

**Done when:** one test flags a client that moves normally but never answers the ping and fails without the change; honest tests pass for the cases above; the check's README is updated; tried in-game or marked untested.

**Known limits:** a client that delays everything looks like bad ping.

**Scope:** medium. Data: available (`Stage.SENT`, `receivedAtMillis`, `pingMillis`). False-positive risk: high, because real connections stall too.

### Velocity: taking only part of the knockback passes

**Detects:** a player who takes, for example, only 80% of the knockback.

**Current approach:** only less than 10% of the upward part is flagged.

**Must not flag:** jumping at the moment of the hit, being on stairs or slabs, low ceilings, several hits at once, and knockback resistance.

**Done when:** one test flags a player who takes 50% many times in a row and fails without the change; honest tests pass for the cases above; the check's README is updated; tried in-game or marked untested.

**Known limits:** a cheat that takes 95% cannot be told apart from normal differences.

**Scope:** medium. Data: available. False-positive risk: high. It needs recordings of real fights to learn the normal spread.

### Velocity: sideways knockback isn't checked

**Detects:** a player who takes the upward part of the knockback but not the sideways part.

**Current approach:** only the upward part is compared.

**Must not flag:** walking or sprinting against the knockback, walls, corners, ice, slime, soul sand, and hitting back, which slows the attacker.

**Done when:** one test flags a player who rises normally but does not move sideways and fails without the change; honest tests pass for the cases above; the check's README is updated; tried in-game or marked untested.

**Known limits:** what the player steers is not known exactly.

**Scope:** large. Data: partly missing, because pressed movement keys are not collected. False-positive risk: high.

### Velocity: walls, water and cobwebs need real recordings

**Detects:** nothing new. This is a possible false flag.

**Current approach:** water, cobwebs, ladders and ceilings are skipped, which was only tested in code.

**Must not flag:** knockback next to a wall, in water, in cobwebs, on ladders, under ceilings, and with netherite armour.

**Done when:** one test replays honest recordings of all of these without a flag and fails without the change; honest tests pass for the cases above; the check's README is updated; tried in-game or marked untested.

**Known limits:** only the settings that were recorded are covered.

**Scope:** small. Data: available. Needs two people. False-positive risk: medium until it is measured.

## Reach

How it works now: [README](../../src/main/java/ac27/checks/combat/reach/README.md)

### Reach: small reach passes against moving targets

**Detects:** a player who hits from 3.3 to 4 blocks at a moving target.

**Current approach:** every place the target was in during the ping time counts, and the shortest distance wins.

**Must not flag:** moving targets, both players moving, changing ping, and targets that teleport.

**Done when:** one test flags hits from 3.8 blocks on a target that walks sideways and fails without the change; honest tests pass for the cases above; the check's README is updated; tried in-game or marked untested.

**Known limits:** the exact position on the client's screen also depends on smoothing between ticks.

**Scope:** large. Data: missing. The core would need to know which target position the client had received. False-positive risk: high.

### Reach: high ping gives more room

**Detects:** a player who fakes a high ping to gain reach.

**Current approach:** the time window for target positions grows with the ping.

**Must not flag:** players with a truly high ping, or one that rises during a fight.

**Done when:** one test flags hits that only fit because of a sudden ping increase and fails without the change; honest tests pass for the cases above; the check's README is updated; tried in-game or marked untested.

**Known limits:** a constantly faked ping looks like a real one.

**Scope:** medium to large. Data: partly missing, because the size of the time window is not visible to a check. False-positive risk: high.

### Reach: weapons with their own reach are skipped

**Detects:** a player who hits from too far away with a spear or a similar weapon.

**Current approach:** hits with such weapons are not measured.

**Must not flag:** every spear at its full normal range, its charge attack, and swapping weapons just before a hit.

**Done when:** one test flags a spear hit well beyond its normal range and fails without the change; honest tests pass for the cases above; the check's README is updated; tried in-game or marked untested.

**Known limits:** none known.

**Scope:** medium. Data: missing. The core does not pass on the range of the weapon. False-positive risk: medium.

## No Swing

How it works now: [README](../../src/main/java/ac27/checks/combat/noswing/README.md)

### No Swing: swinging sometimes passes

**Detects:** a player who swings only on some hits.

**Current approach:** one swing resets the count of missing swings.

**Must not flag:** lost or delayed packets, hits while mining, and several hits in one tick.

**Done when:** one test flags a player who misses the swing on two of every three hits and fails without the change; honest tests pass for the cases above; the check's README is updated; tried in-game or marked untested.

**Known limits:** a cheat that swings on almost every hit passes.

**Scope:** small. Data: available. False-positive risk: medium, until a real client confirms that every hit has a swing.

### No Swing: spear stabs aren't covered

**Detects:** a player who stabs with a spear without the matching arm movement.

**Current approach:** stabbing uses a different packet, which the check does not see.

**Must not flag:** normal stabs, charge attacks, and switching between a spear and another weapon.

**Done when:** one test flags stabs without a swing and fails without the change; honest tests pass for the cases above; the check's README is updated; tried in-game or marked untested.

**Known limits:** it is not confirmed what a real client sends for a stab.

**Scope:** medium. Data: missing. Record what a normal client sends first. False-positive risk: medium.

## Click Rate

How it works now: [README](../../src/main/java/ac27/checks/combat/clickrate/README.md)

### Click Rate: slow autoclickers pass

**Detects:** an autoclicker that stays under 22 clicks per second.

**Current approach:** only the rate is checked.

**Must not flag:** fast but honest clicking of any style.

**Done when:** no test, because the rate alone cannot tell the two apart. Close this in favour of `click-variance` and `click-distribution`.

**Known limits:** this check cannot solve it.

**Scope:** small. A decision, not code. Lowering the limit would flag honest players.

### Click Rate: drag clicking can cause false flags

**Detects:** nothing new. This is a possible false flag.

**Current approach:** flags more than 22 clicks per second, averaged over two seconds.

**Must not flag:** drag clicking and butterfly clicking.

**Done when:** one test replays an honest recording of drag clicking without a flag, or the README states that it is flagged and fails without the change; honest tests pass for the cases above; the check's README is updated; tried in-game or marked untested.

**Known limits:** drag clicking can look exactly like an autoclicker.

**Scope:** small. Data: available. Needs recordings. False-positive risk: high for this group of players.

### Click Rate: clicks right after digging aren't counted

**Detects:** an autoclicker that taps a block in between to hide its clicks.

**Current approach:** swings are ignored for 8 ticks after digging, because the client keeps swinging while the button is held.

**Must not flag:** holding the button to mine, mining many soft blocks, and switching between mining and hitting.

**Done when:** one test flags 30 clicks per second with a tap on a block every 8 ticks and fails without the change; honest tests pass for the cases above; the check's README is updated; tried in-game or marked untested.

**Known limits:** swings from mining and from clicking look the same.

**Scope:** medium. Data: the 8 ticks are in core. Report what is missing before changing it. False-positive risk: high.

## Click Variance

How it works now: [README](../../src/main/java/ac27/checks/combat/clickvariance/README.md)

### Click Variance: random delays pass

**Detects:** an autoclicker that adds random delays.

**Current approach:** only the size of the variation is checked, not its shape.

**Must not flag:** honest clicking of any style.

**Done when:** no test here. The shape of the delays belongs in `click-distribution`.

**Known limits:** this check only catches simple autoclickers.

**Scope:** small. A decision, not code. Close it once `click-distribution` exists.

### Click Variance: uneven speeds pass

**Detects:** a steady autoclicker whose rhythm doesn't fit whole ticks, such as 12 clicks per second.

**Current approach:** gaps are counted in whole ticks, so an even rhythm alternates between 1 and 2.

**Must not flag:** steady clicking by hand, and low frame rates.

**Done when:** one test flags an even 12 clicks per second and fails without the change; honest tests pass for the cases above; the check's README is updated; tried in-game or marked untested.

**Known limits:** network delay blurs the exact time.

**Scope:** medium. Data: partly missing, because `Swing` has no arrival time. False-positive risk: high.

### Click Variance: we need recordings of real clicking

**Detects:** nothing new. This is a possible false flag.

**Current approach:** the limit of 0.1 ticks is an estimate.

**Must not flag:** steady clicking by hand at different speeds, by different people.

**Done when:** one test replays honest recordings from several people without a flag and fails without the change; honest tests pass for the cases above; the check's README is updated; tried in-game or marked untested.

**Known limits:** a few people do not represent everyone.

**Scope:** small. Needs no code. False-positive risk: high until it is measured.

## FastBreak

How it works now: [README](../../src/main/java/ac27/checks/world/fastbreak/README.md)

### FastBreak: breaking up to 20% faster passes

**Detects:** a player who breaks blocks slightly too fast.

**Current approach:** at least 80% of the needed digging time is enough.

**Must not flag:** every tool, enchantment and effect; landing, jumping or leaving water during a dig; high ping.

**Done when:** one test flags blocks that break 10% too fast, many times in a row and fails without the change; honest tests pass for the cases above; the check's README is updated; tried in-game or marked untested.

**Known limits:** small differences between the server and the client always remain.

**Scope:** medium. Data: available (`BlockBroken.progress`). False-positive risk: high without recordings.

### FastBreak: skipping the pause between blocks isn't checked

**Detects:** a player who starts on the next block without the normal short pause.

**Current approach:** only the digging time of each block is checked.

**Must not flag:** blocks that break instantly, creative mode, and letting go of the button between blocks, which may skip the pause legitimately.

**Done when:** one test flags many blocks in a row without a pause and fails without the change; honest tests pass for the cases above; the check's README is updated; tried in-game or marked untested.

**Known limits:** the exact pause has to be measured on a normal client first.

**Scope:** medium. Data: missing, because the start of a dig is not an event. False-positive risk: medium.

### FastBreak: instant blocks aren't checked

**Detects:** a player who breaks a block instantly when their tool doesn't allow it.

**Current approach:** no finish packet follows an instant break, so there is no `BlockBroken` event.

**Must not flag:** blocks that really break instantly, such as grass and torches, or soft blocks with Efficiency and Haste.

**Done when:** one test flags stone that breaks instantly by hand and fails without the change; honest tests pass for the cases above; the check's README is updated; tried in-game or marked untested.

**Known limits:** it is not confirmed whether Paper already refuses this.

**Scope:** medium. Data: missing. First check what Paper does by itself. False-positive risk: medium.

## FastPlace

How it works now: [README](../../src/main/java/ac27/checks/world/fastplace/README.md)

### FastPlace: moderate fast placing passes

**Detects:** a player who removed the delay between blocks while holding the button.

**Current approach:** only more than 18 per second is flagged. Holding the button gives 5.

**Must not flag:** fast clicking, bridging techniques, and using both hands.

**Done when:** one test flags a perfectly even 10 per second over a long time and fails without the change; honest tests pass for the cases above; the check's README is updated; tried in-game or marked untested.

**Known limits:** holding the button and clicking send the same packet.

**Scope:** medium. Data: available. False-positive risk: medium.

### FastPlace: clicks that place nothing are counted

**Detects:** nothing new. This makes the check less exact.

**Current approach:** `BlockPlaced` means that a block item was used on a block, even when nothing was placed.

**Must not flag:** fast clicking on doors, chests and buttons while holding a block.

**Done when:** one test clicks a door 20 times per second without a flag and fails without the change; honest tests pass for the cases above; the check's README is updated; tried in-game or marked untested.

**Known limits:** none known.

**Scope:** medium. Data: missing. The core would need to tell whether a block appeared. False-positive risk: low.

### FastPlace: drag clicking can cause false flags

**Detects:** nothing new. This is a possible false flag.

**Current approach:** flags more than 18 per second.

**Must not flag:** bridging with drag clicking.

**Done when:** one test replays an honest recording of it without a flag, or the README states that it is flagged and fails without the change; honest tests pass for the cases above; the check's README is updated; tried in-game or marked untested.

**Known limits:** it can look exactly like a cheat.

**Scope:** small. Data: available. Needs recordings. False-positive risk: high for this group of players.

## Timer

How it works now: [README](../../src/main/java/ac27/checks/protocol/timer/README.md)

### Timer: saving up time passes

**Detects:** a player who runs the game slowly for a while and then fast.

**Current approach:** a client may catch up on up to 5 seconds.

**Must not flag:** real lag spikes, Wi-Fi drops, and a slow computer that recovers.

**Done when:** one test flags a client that runs slowly and then fast, over and over and fails without the change; honest tests pass for the cases above; the check's README is updated; tried in-game or marked untested.

**Known limits:** a single burst looks like a recovering connection.

**Scope:** medium. Data: `receivedAtMillis` is available. False-positive risk: high.

### Timer: small speedups take long to catch

**Detects:** a player whose game is 1 to 5% too fast.

**Current approach:** flags when the client is 1 second ahead, which takes 100 seconds at 1%.

**Must not flag:** a computer clock that runs slightly wrong, and long play sessions.

**Done when:** one test flags 3% too fast within 20 seconds and fails without the change; honest tests pass for the cases above; the check's README is updated; tried in-game or marked untested.

**Known limits:** very small speedups cannot be told apart from a wrong clock.

**Scope:** medium. Data: available. False-positive risk: medium.

### Timer: slow games aren't flagged

**Detects:** a player who slows their game down, for example to hang in the air.

**Current approach:** only a client that gets ahead is flagged.

**Must not flag:** a slow computer, a bad connection, and a game in the background.

**Done when:** one test flags a slow game only while it gives an advantage, such as in mid-air and fails without the change; honest tests pass for the cases above; the check's README is updated; tried in-game or marked untested.

**Known limits:** a slow computer looks the same.

**Scope:** medium to large. Data: available. False-positive risk: very high. It may be better left undone.

## Bad Packets

How it works now: [README](../../src/main/java/ac27/checks/protocol/badpackets/README.md)

### Bad Packets: only two impossible values are known

**Detects:** a client that sends other values or combinations the normal game never sends.

**Current approach:** a hotbar slot outside 0 to 8, and a look angle beyond 90 degrees.

**Must not flag:** normal play, teleports, riding, common client mods, and players who join through a version translator.

**Done when:** one test flags the new impossible value and fails without the change; honest tests pass for the cases above; the check's README is updated; tried in-game or marked untested.

**Known limits:** every value needs proof that a normal client cannot send it.

**Scope:** small for each value. One pull request per value. Data: depends on the value. False-positive risk: low if it is proven.

### Bad Packets: other mods might send odd values

**Detects:** nothing new. This is a possible false flag.

**Current approach:** both rules apply to every client.

**Must not flag:** common client mods, controller mods, and version translators such as ViaVersion.

**Done when:** one test replays recordings with popular mods without a flag and fails without the change; honest tests pass for the cases above; the check's README is updated; tried in-game or marked untested.

**Known limits:** not every mod can be tested.

**Scope:** small. Needs no code. False-positive risk: low.
