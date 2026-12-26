import {
  GRAVITY, JUMP_VELOCITY, PLAYER_HEIGHT, PLAYER_WIDTH, VERTICAL_DRAG, WALK_SPEED,
} from './physicsConstants';
import type { PlayerInput } from './playerInput';
import { type Vec3, vec3 } from './vec3';
import { isSolid, type WorldView } from './world';

/** Where a player is and how they move. */
export interface Motion {
  readonly position: Vec3;
  readonly velocity: Vec3;
  readonly onGround: boolean;
}

type Axis = 'x' | 'y' | 'z';

/** Merely touching a block does not count as overlapping it. */
const TOUCH_TOLERANCE = 1e-7;

/** The velocity a legitimate player gets from this input, before hitting anything. */
export function legitVelocity(motion: Motion, input: PlayerInput): Vec3 {
  const length = Math.hypot(input.forward, input.strafe);
  const speed = length > 0 ? WALK_SPEED / length : 0;
  const sin = Math.sin(input.yaw);
  const cos = Math.cos(input.yaw);
  return vec3(
    (input.forward * sin + input.strafe * cos) * speed,
    motion.onGround && input.up ? JUMP_VELOCITY : (motion.velocity.y - GRAVITY) * VERTICAL_DRAG,
    (-input.forward * cos + input.strafe * sin) * speed,
  );
}

/** Moves by `wanted`, stopping at solid blocks. Height is resolved first, then X, then Z. */
export function move(motion: Motion, wanted: Vec3, world: WorldView): Motion {
  let at = motion.position;
  const dy = clip(at, wanted.y, 'y', world);
  at = vec3(at.x, at.y + dy, at.z);
  const dx = clip(at, wanted.x, 'x', world);
  at = vec3(at.x + dx, at.y, at.z);
  const dz = clip(at, wanted.z, 'z', world);
  at = vec3(at.x, at.y, at.z + dz);

  return {
    position: at,
    // clip() returns its input untouched unless something was in the way.
    velocity: vec3(dx === wanted.x ? dx : 0, dy === wanted.y ? dy : 0, dz === wanted.z ? dz : 0),
    onGround: wanted.y < 0 && dy !== wanted.y,
  };
}

/** How far the player's box can travel along one axis before touching a solid block. */
function clip(at: Vec3, wanted: number, axis: Axis, world: WorldView): number {
  if (wanted === 0) {
    return 0;
  }
  const half = PLAYER_WIDTH / 2;
  const min = vec3(at.x - half, at.y, at.z - half);
  const max = vec3(at.x + half, at.y + PLAYER_HEIGHT, at.z + half);
  const first = (a: Axis) => Math.floor(min[a] + TOUCH_TOLERANCE + (a === axis ? Math.min(wanted, 0) : 0));
  const last = (a: Axis) => Math.floor(max[a] - TOUCH_TOLERANCE + (a === axis ? Math.max(wanted, 0) : 0));

  let allowed = wanted;
  for (let x = first('x'); x <= last('x'); x++) {
    for (let y = first('y'); y <= last('y'); y++) {
      for (let z = first('z'); z <= last('z'); z++) {
        const pos = vec3(x, y, z);
        if (!isSolid(world.blockAt(pos))) {
          continue;
        }
        const near = pos[axis];
        if (wanted > 0 && near >= max[axis] - TOUCH_TOLERANCE) {
          allowed = Math.min(allowed, Math.max(0, near - max[axis]));
        } else if (wanted < 0 && near + 1 <= min[axis] + TOUCH_TOLERANCE) {
          allowed = Math.max(allowed, Math.min(0, near + 1 - min[axis]));
        }
      }
    }
  }
  return allowed;
}
