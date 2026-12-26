import { type Check, flag, OK } from '../../core/check';
import { distance } from '../../core/vec3';

const MAX_DISTANCE = 6;

/**
 * Starter rule: a target must exist and be within 6 blocks.
 *
 * Known holes: 6 blocks is far too generous, and walls, view direction and hit rate are ignored.
 */
export default function starterAttackDistance(): Check {
  return {
    id: 'starter-attack-distance',
    onPacket(packet, observed, world) {
      if (packet.type !== 'attack') {
        return OK;
      }
      const target = world.targetPosition(packet.targetId);
      if (!target) {
        return flag(1, 'attacked a target that does not exist');
      }
      const away = distance(target, observed.position);
      return away > MAX_DISTANCE
        ? flag(1, `hit a target ${away.toFixed(1)} blocks away, limit is ${MAX_DISTANCE}`)
        : OK;
    },
  };
}
