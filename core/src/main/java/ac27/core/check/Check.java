package ac27.core.check;

import ac27.core.packet.Packet;
import ac27.core.world.WorldView;

/**
 * One anticheat rule.
 *
 * <p>To add a check, put a public class with a public no-argument constructor anywhere under the
 * {@code ac27.checks} package. The game finds it by itself; there is no list to edit.
 *
 * <p>A new instance is created for every run, so a check can remember things in its own fields.
 * Checks must be deterministic: no clocks, no randomness, no files, no network.
 */
public interface Check {
    /** A short unique name such as {@code "speed"}. */
    String id();

    /**
     * Judges one packet.
     *
     * @param packet what the client claims
     * @param observed what the server knew just before this packet arrived
     * @param world the map, read-only
     */
    Verdict onPacket(Packet packet, PlayerState observed, WorldView world);
}
