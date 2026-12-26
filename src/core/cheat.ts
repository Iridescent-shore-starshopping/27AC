import type { Motion } from './motion';
import type { PlayerInput } from './playerInput';
import type { Vec3 } from './vec3';

/** A cheat tool. It can only change this game's own simulated client. */
export interface Cheat {
  /** The name shown on screen. */
  readonly name: string;
  /**
   * Replaces the velocity the client is about to move with. Walls still stop the player.
   *
   * @param legit the velocity a legitimate client would use
   */
  changeVelocity(legit: Vec3, motion: Motion, input: PlayerInput): Vec3;
}
