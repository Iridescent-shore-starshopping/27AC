package ac27.core.packet;

import ac27.core.Vec3;

/**
 * "I am here now." An honest client sends exactly one per tick.
 *
 * @param position the player's feet
 * @param yaw view direction in radians: 0 looks towards -Z, positive turns right
 * @param pitch view direction in radians: positive looks up
 * @param onGround whether the client says it is standing on something
 */
public record MovePacket(Vec3 position, double yaw, double pitch, boolean onGround) implements Packet {}
