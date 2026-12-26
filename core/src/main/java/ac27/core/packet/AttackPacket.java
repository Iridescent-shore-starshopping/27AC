package ac27.core.packet;

/** "I hit this target." */
public record AttackPacket(int targetId) implements Packet {}
