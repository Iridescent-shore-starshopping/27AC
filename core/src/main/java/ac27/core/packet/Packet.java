package ac27.core.packet;

/** Something the client tells the server. Every field is a claim that may be a lie. */
public sealed interface Packet permits MovePacket, AttackPacket, PlaceBlockPacket {}
