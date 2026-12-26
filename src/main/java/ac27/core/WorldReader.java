package ac27.core;

import java.util.EnumSet;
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
    private static final float NORMAL_TICK_RATE = 20;
    private static final double GROUND_DEPTH = 0.55;
    private static final double WALL_DISTANCE = 0.05;
    private static final double CEILING_DISTANCE = 0.5;
    /** How deep the body must be in a block, so that touching it doesn't count. */
    private static final double INSIDE_DEPTH = 0.05;

    private static final Set<Material> STICKY = Set.of(
            Material.COBWEB, Material.POWDER_SNOW, Material.HONEY_BLOCK, Material.SWEET_BERRY_BUSH);

    private WorldReader() {
    }

    static Snapshot snapshot(Player player, Position feet) {
        return new Snapshot(surroundings(player, feet), movement(player), exemptionCauses(player));
    }

    private static Surroundings surroundings(Player player, Position feet) {
        World world = player.getWorld();
        if (!world.isChunkLoaded(floor(feet.x()) >> 4, floor(feet.z()) >> 4)) {
            return Surroundings.of(Contact.UNLOADED_CHUNK);
        }

        var body = new BoundingBox(
                feet.x() - HALF_WIDTH, feet.y(), feet.z() - HALF_WIDTH,
                feet.x() + HALF_WIDTH, feet.y() + player.getHeight(), feet.z() + HALF_WIDTH);
        var below = new BoundingBox(
                body.getMinX(), feet.y() - GROUND_DEPTH, body.getMinZ(),
                body.getMaxX(), feet.y() + 0.01, body.getMaxZ());
        var core = body.clone().expand(-INSIDE_DEPTH);
        // Starts above the feet, so the floor and low steps don't count as walls.
        var sides = new BoundingBox(
                body.getMinX() - WALL_DISTANCE, feet.y() + 0.1, body.getMinZ() - WALL_DISTANCE,
                body.getMaxX() + WALL_DISTANCE, body.getMaxY() - 0.1, body.getMaxZ() + WALL_DISTANCE);

        var above = new BoundingBox(
                body.getMinX(), body.getMaxY(), body.getMinZ(),
                body.getMaxX(), body.getMaxY() + CEILING_DISTANCE, body.getMaxZ());

        var contacts = EnumSet.noneOf(Contact.class);
        // Starts one block lower, because fences and walls are taller than their own block.
        for (int y = floor(below.getMinY()) - 1; y <= floor(above.getMaxY()); y++) {
            for (int x = floor(sides.getMinX()); x <= floor(sides.getMaxX()); x++) {
                for (int z = floor(sides.getMinZ()); z <= floor(sides.getMaxZ()); z++) {
                    if (!world.isChunkLoaded(x >> 4, z >> 4)) {
                        continue;
                    }
                    Block block = world.getBlockAt(x, y, z);
                    Material type = block.getType();
                    if (type.isAir()) {
                        continue;
                    }
                    addSolidContacts(contacts, block, type, below, core, sides, above);
                    addSoftContacts(contacts, block, type, below, body);
                }
            }
        }
        if (standsOnEntity(player, below)) {
            contacts.add(Contact.GROUND);
        }
        return new Surroundings(contacts);
    }

    private static void addSolidContacts(Set<Contact> contacts, Block block, Material type,
            BoundingBox below, BoundingBox core, BoundingBox sides, BoundingBox above) {
        for (BoundingBox part : block.getCollisionShape().getBoundingBoxes()) {
            part.shift(block.getX(), block.getY(), block.getZ());
            if (part.overlaps(below)) {
                contacts.add(Contact.GROUND);
                if (Tag.ICE.isTagged(type)) {
                    contacts.add(Contact.ICE);
                }
                if (type == Material.SLIME_BLOCK || Tag.BEDS.isTagged(type)) {
                    contacts.add(Contact.BOUNCY);
                }
            }
            if (part.overlaps(above)) {
                contacts.add(Contact.CEILING);
            }
            if (part.overlaps(core)) {
                contacts.add(Contact.INSIDE_BLOCK);
            } else if (part.overlaps(sides)) {
                contacts.add(Contact.WALL);
            }
        }
    }

    private static void addSoftContacts(Set<Contact> contacts, Block block, Material type,
            BoundingBox below, BoundingBox body) {
        var cube = BoundingBox.of(block);
        boolean touchesBody = cube.overlaps(body);
        boolean touchesBelow = cube.overlaps(below);
        if (!touchesBody && !touchesBelow) {
            return;
        }
        if (STICKY.contains(type)) {
            contacts.add(Contact.STICKY);
        }
        if (Tag.CLIMBABLE.isTagged(type)) {
            contacts.add(Contact.CLIMBABLE);
        }
        if (!block.getWorld().getFluidData(block.getLocation()).getFluidType().equals(Fluid.EMPTY)) {
            contacts.add(touchesBody ? Contact.LIQUID : Contact.LIQUID_BELOW);
        }
    }

    private static boolean standsOnEntity(Player player, BoundingBox below) {
        return !player.getWorld().getNearbyEntities(below, entity ->
                entity instanceof Boat || entity instanceof Shulker || entity instanceof HappyGhast).isEmpty();
    }

    private static Movement movement(Player player) {
        return new Movement(
                player.isSprinting(), player.isSneaking(), player.isSwimming(), player.isGliding(),
                player.isHandRaised(),
                attribute(player, Attribute.MOVEMENT_SPEED, 0.1),
                attribute(player, Attribute.STEP_HEIGHT, 0.6),
                player.getPing());
    }

    private static Set<Exemption> exemptionCauses(Player player) {
        var causes = EnumSet.noneOf(Exemption.class);
        if (player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.SPECTATOR
                || player.getAllowFlight()) {
            causes.add(Exemption.FLIGHT_ALLOWED);
        }
        if (player.isDead() || player.isSleeping()) {
            causes.add(Exemption.INACTIVE);
        }
        if (player.isInsideVehicle()) {
            causes.add(Exemption.VEHICLE);
        }
        if (player.isGliding() || player.isRiptiding()) {
            causes.add(Exemption.GLIDING);
        }
        if (hasAnyEffect(player, PotionEffectType.LEVITATION, PotionEffectType.SLOW_FALLING,
                PotionEffectType.JUMP_BOOST)) {
            causes.add(Exemption.FALL_EFFECT);
        }
        if (hasAnyEffect(player, PotionEffectType.SPEED, PotionEffectType.SLOWNESS,
                PotionEffectType.DOLPHINS_GRACE)) {
            causes.add(Exemption.SPEED_EFFECT);
        }
        if (isChanged(player, Attribute.GRAVITY, 0.08)
                || isChanged(player, Attribute.JUMP_STRENGTH, 0.42)
                || isChanged(player, Attribute.SCALE, 1)) {
            causes.add(Exemption.ATTRIBUTE);
        }
        var ticks = player.getServer().getServerTickManager();
        if (!ticks.isRunningNormally() || ticks.getTickRate() != NORMAL_TICK_RATE) {
            causes.add(Exemption.TICK_RATE);
        }
        return causes;
    }

    private static boolean hasAnyEffect(Player player, PotionEffectType... effects) {
        for (PotionEffectType effect : effects) {
            if (player.hasPotionEffect(effect)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isChanged(Player player, Attribute attribute, double normal) {
        return Math.abs(attribute(player, attribute, normal) - normal) > 1e-4;
    }

    private static double attribute(Player player, Attribute attribute, double fallback) {
        var instance = player.getAttribute(attribute);
        return instance == null ? fallback : instance.getValue();
    }

    private static int floor(double value) {
        return (int) Math.floor(value);
    }
}
