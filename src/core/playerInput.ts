/** What the player is pressing during one tick. */
export interface PlayerInput {
  /** 1 for forwards, -1 for backwards, 0 for neither. */
  readonly forward: number;
  /** 1 for right, -1 for left, 0 for neither. */
  readonly strafe: number;
  /** The jump key, which some cheats also use to rise. */
  readonly up: boolean;
  /** The descend key, only used by cheats. */
  readonly down: boolean;
  /** View direction in radians: 0 looks towards -Z, positive turns right. */
  readonly yaw: number;
  /** View direction in radians: positive looks up. */
  readonly pitch: number;
}

export const NO_INPUT: PlayerInput = { forward: 0, strafe: 0, up: false, down: false, yaw: 0, pitch: 0 };
