package ac27.core;

import io.papermc.paper.datacomponent.DataComponentTypes;
import java.util.ArrayList;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.util.BoundingBox;

/** Adds what only the server knows to one player's incoming packets. Main thread only. */
final class PlayerTracker {

    private static final double[] EYE_HEIGHTS = {1.62, 1.27};

    private final Player player;
    private final TargetHistory targets;
    private final Hands hands = new Hands();
    private Incoming.DigStarted digBlock;
    private Material digType;
    private double digSpeed;

    PlayerTracker(Player player, TargetHistory targets) {
        this.player = player;
        this.targets = targets;
    }

    /** Returns null if checks don't need to know about it. */
    Step process(Incoming incoming, int serverTick) {
        PlayerEvent event = switch (incoming) {
            case Incoming.TickEnded(ClientTick tick) -> {
                hands.tick(currentDigSpeed());
                yield tick;
            }
            case Incoming.Ready(PlayerEvent ready) -> ready;
            case Incoming.Attacked attacked -> attack(attacked, serverTick);
            case Incoming.DigStarted dig -> {
                digBlock = dig;
                digType = typeAt(dig);
                digSpeed = breakSpeed(dig);
                hands.startDigging(digSpeed);
                yield null;
            }
            case Incoming.DigFinished(int x, int y, int z) -> {
                boolean sameBlock = new Incoming.DigStarted(x, y, z).equals(digBlock);
                yield sameBlock ? hands.finishDigging() : null;
            }
            case Incoming.DigCancelled() -> {
                hands.stopDigging();
                yield null;
            }
            case Incoming.UsedOnBlock used -> place(used);
            case Incoming.Swung() -> hands.swing();
        };
        return switch (event) {
            case null -> null;
            case ClientTick tick -> new Step.Tick(tick, WorldReader.snapshot(player, tick.position()));
            default -> new Step.Happened(event);
        };
    }

    private Attack attack(Incoming.Attacked attacked, int serverTick) {
        double reach = attribute(Attribute.ENTITY_INTERACTION_RANGE, 3);
        var boxes = targets.visible(attacked.targetId(), serverTick, player.getPing());
        // Some weapons bring their own reach, which this can't judge.
        boolean ownReach = player.getInventory().getItemInMainHand().hasData(DataComponentTypes.ATTACK_RANGE);
        if (boxes.isEmpty() || ownReach) {
            return new Attack(attacked.targetId(), 0, reach, 0);
        }
        double distance = Double.MAX_VALUE;
        double angle = 180;
        for (Position feet : new Position[] {attacked.from(), attacked.before()}) {
            for (double eyes : eyeHeights()) {
                for (Box box : boxes) {
                    distance = Math.min(distance, box.distance(feet.x(), feet.y() + eyes, feet.z()));
                    angle = Math.min(angle, box.angle(
                            feet.x(), feet.y() + eyes, feet.z(), attacked.yaw(), attacked.pitch()));
                }
            }
        }
        return new Attack(attacked.targetId(), distance, reach, angle);
    }

    private BlockPlaced place(Incoming.UsedOnBlock used) {
        var inventory = player.getInventory();
        var item = used.mainHand() ? inventory.getItemInMainHand() : inventory.getItemInOffHand();
        if (!item.getType().isBlock() || item.isEmpty()) {
            return null;
        }
        var block = new Box(used.x(), used.y(), used.z(), used.x() + 1.0, used.y() + 1.0, used.z() + 1.0);
        double distance = Double.MAX_VALUE;
        for (double eyes : eyeHeights()) {
            distance = Math.min(distance,
                    block.distance(used.from().x(), used.from().y() + eyes, used.from().z()));
        }
        return new BlockPlaced(distance, attribute(Attribute.BLOCK_INTERACTION_RANGE, 4.5));
    }

    /** The pose may have changed since the packet, so every likely eye height counts. */
    private Iterable<Double> eyeHeights() {
        var heights = new ArrayList<Double>();
        heights.add(player.getEyeHeight());
        for (double height : EYE_HEIGHTS) {
            heights.add(height);
        }
        return heights;
    }

    private double currentDigSpeed() {
        // Once the server has removed the block, its speed says nothing any more.
        if (hands.isDigging() && typeAt(digBlock) == digType) {
            digSpeed = breakSpeed(digBlock);
        }
        return digSpeed;
    }

    private double breakSpeed(Incoming.DigStarted dig) {
        if (player.getGameMode() == GameMode.CREATIVE || typeAt(dig).isAir()) {
            return 1;
        }
        double speed = player.getWorld().getBlockAt(dig.x(), dig.y(), dig.z()).getBreakSpeed(player);
        return Double.isFinite(speed) ? speed : 1;
    }

    private Material typeAt(Incoming.DigStarted dig) {
        // Never load a chunk just because a packet named it.
        if (!player.getWorld().isChunkLoaded(dig.x() >> 4, dig.z() >> 4)) {
            return Material.AIR;
        }
        return player.getWorld().getBlockAt(dig.x(), dig.y(), dig.z()).getType();
    }

    private double attribute(Attribute attribute, double fallback) {
        var instance = player.getAttribute(attribute);
        return instance == null ? fallback : instance.getValue();
    }

    static Box box(BoundingBox box) {
        return new Box(box.getMinX(), box.getMinY(), box.getMinZ(), box.getMaxX(), box.getMaxY(), box.getMaxZ());
    }
}
