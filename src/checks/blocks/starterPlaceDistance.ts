import { type Check, flag, OK } from '../../core/check';
import { distance } from '../../core/vec3';
import { blockCenter } from '../../core/world';

const MAX_DISTANCE = 8;

/**
 * Starter rule: a block must be placed within 8 blocks of the player.
 *
 * Known holes: 8 blocks is far too generous, blocks may float in the air, and speed is ignored.
 */
export default function starterPlaceDistance(): Check {
  return {
    id: 'starter-place-distance',
    onPacket(packet, observed) {
      if (packet.type !== 'placeBlock') {
        return OK;
      }
      const away = distance(blockCenter(packet.pos), observed.position);
      return away > MAX_DISTANCE
        ? flag(1, `placed a block ${away.toFixed(1)} blocks away, limit is ${MAX_DISTANCE}`)
        : OK;
    },
  };
}
