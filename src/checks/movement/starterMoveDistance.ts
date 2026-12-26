import { type Check, flag, OK } from '../../core/check';
import { horizontalDistance } from '../../core/vec3';

const MAX_DISTANCE = 1;

/**
 * Starter rule: one packet may not move the player more than 1 block sideways.
 *
 * Known holes: walking covers only 0.215 blocks, so moving four times too fast still passes, and
 * height is ignored completely.
 */
export default function starterMoveDistance(): Check {
  return {
    id: 'starter-move-distance',
    onPacket(packet, observed) {
      if (packet.type !== 'move') {
        return OK;
      }
      const moved = horizontalDistance(packet.position, observed.position);
      return moved > MAX_DISTANCE
        ? flag(1, `moved ${moved.toFixed(1)} blocks in one packet, limit is ${MAX_DISTANCE}`)
        : OK;
    },
  };
}
