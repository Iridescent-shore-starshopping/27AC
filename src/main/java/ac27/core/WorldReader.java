package ac27.core;

import java.util.Set;
import org.bukkit.Fluid;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.Block;
import org.bukkit.entity.Boat;
import org.bukkit.entity.HappyGhast;
import org.bukkit.entity.Player;
import org.bukkit.entity.Shulker;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.BoundingBox;

/** Reads the world and the player's state. Main thread only. */
final class WorldReader {

    private static final double HALF_WIDTH = 0.3;
    private static final double HEIGHT = 1.8;
    private static final double SUPPORT_DEPTH = 0.55;

    private static final Set<Material> SLOWS_FALLING = Set.of(
            Material.COBWEB, Material.POWDER_SNOW, Material.HONEY_BLOCK, Material.SWEET_BERRY_BUSH);

    private WorldReader() {
    }

    static Surroundings surroundings(Player player, Position feet) {
        World world = player.getWorld();
        if (!world.isChunkLoaded((int) Math.floor(feet.x()) >> 4, (int) Math.floor(feet.z()) >> 4)) {
            // The client can't fall into a chunk it doesn't have, so give it the benefit of the doubt.
            return new Surroundings(true, false, false);
        }

        var body = new BoundingBox(
                feet.x() - HALF_WIDTH, feet.y(), feet.z() - HALF_WIDTH,
                feet.x() + HALF_WIDTH, feet.y() + HEIGHT, feet.z() + HALF_WIDTH);
        var below = new BoundingBox(
                body.getMinX(), feet.y() - SUPPORT_DEPTH, body.getMinZ(),
                body.getMaxX(), feet.y() + 0.01, body.getMaxZ());

        boolean support = false;
        boolean bouncy = false;
        boolean slowsFalling = false;
        // Start one block lower, because fences and walls are taller than their own block.
        for (int y = floor(below.getMinY()) - 1; y <= floor(body.getMaxY()); y++) {
            for (int x = floor(body.getMinX()); x <= floor(body.getMaxX()); x++) {
                for (int z = floor(body.getMinZ()); z <= floor(body.getMaxZ()); z++) {
                    if (!world.isChunkLoaded(x >> 4, z >> 4)) {
                        continue;
                    }
                    Block block = world.getBlockAt(x, y, z);
                    Material type = block.getType();
                    if (type.isAir()) {
                        continue;
                    }
                    if (supports(block, below)) {
                        support = true;
                        bouncy |= type == Material.SLIME_BLOCK || Tag.BEDS.isTagged(type);
                    }
                    if (y >= floor(below.getMinY())) {
                        slowsFalling |= SLOWS_FALLING.contains(type)
                                || Tag.CLIMBABLE.isTagged(type)
                                || hasFluid(world, block);
                    }
                }
            }
        }
        if (!support) {
            support = !world.getNearbyEntities(below, entity -> entity != player
                    && (entity instanceof Boat || entity instanceof Shulker || entity instanceof HappyGhast))
                    .isEmpty();
        }
        return new Surroundings(support, slowsFalling, bouncy);
    }

    /** Names whatever changes this player's physics right now, or returns null. */
    static String alteredPhysics(Player player) {
        if (player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.SPECTATOR
                || player.getAllowFlight()) {
            return "allowed to fly";
        }
        if (player.isDead() || player.isSleeping()) {
            return "dead or asleep";
        }
        if (player.isInsideVehicle()) {
            return "in a vehicle";
        }
        if (player.isGliding() || player.isRiptiding()) {
            return "elytra or riptide";
        }
        if (player.hasPotionEffect(PotionEffectType.LEVITATION)
                || player.hasPotionEffect(PotionEffectType.SLOW_FALLING)
                || player.hasPotionEffect(PotionEffectType.JUMP_BOOST)) {
            return "potion effect";
        }
        if (isChanged(player, Attribute.GRAVITY, 0.08)
                || isChanged(player, Attribute.JUMP_STRENGTH, 0.42)
                || isChanged(player, Attribute.SCALE, 1)) {
            return "changed attribute";
        }
        return null;
    }

    private static boolean isChanged(Player player, Attribute attribute, double normal) {
        var instance = player.getAttribute(attribute);
        return instance != null && Math.abs(instance.getValue() - normal) > 1e-4;
    }

    private static boolean supports(Block block, BoundingBox below) {
        for (BoundingBox part : block.getCollisionShape().getBoundingBoxes()) {
            if (part.shift(block.getX(), block.getY(), block.getZ()).overlaps(below)) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasFluid(World world, Block block) {
        return !world.getFluidData(block.getLocation()).getFluidType().equals(Fluid.EMPTY);
    }

    private static int floor(double value) {
        return (int) Math.floor(value);
    }
}
