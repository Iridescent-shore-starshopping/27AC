package ac27.core.packet;

import ac27.core.world.BlockPos;

/** "I placed a block here." */
public record PlaceBlockPacket(BlockPos pos) implements Packet {}
