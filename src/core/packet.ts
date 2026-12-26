import type { Vec3 } from './vec3';
import type { BlockPos } from './world';

/** "I am here now." An honest client sends exactly one per tick. */
export interface MovePacket {
  readonly type: 'move';
  /** The player's feet. */
  readonly position: Vec3;
  /** View direction in radians: 0 looks towards -Z, positive turns right. */
  readonly yaw: number;
  /** View direction in radians: positive looks up. */
  readonly pitch: number;
  /** Whether the client says it is standing on something. */
  readonly onGround: boolean;
}

/** "I hit this target." */
export interface AttackPacket {
  readonly type: 'attack';
  readonly targetId: number;
}

/** "I placed a block here." */
export interface PlaceBlockPacket {
  readonly type: 'placeBlock';
  readonly pos: BlockPos;
}

/** Something the client tells the server. Every field is a claim that may be a lie. */
export type Packet = MovePacket | AttackPacket | PlaceBlockPacket;
