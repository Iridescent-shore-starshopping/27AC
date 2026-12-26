import type { Cheat } from '../core/cheat';
import { vec3 } from '../core/vec3';

const VERTICAL_SPEED = 0.25;

/** Ignores gravity. Hovers by default; the jump and descend keys change height. */
export const fly: Cheat = {
  name: 'Fly',
  changeVelocity(legit, _motion, input) {
    const vertical = (input.up ? VERTICAL_SPEED : 0) - (input.down ? VERTICAL_SPEED : 0);
    return vec3(legit.x, vertical, legit.z);
  },
};
