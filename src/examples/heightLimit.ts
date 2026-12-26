import { type Check, flag, OK } from '../core/check';

const MAX_HEIGHT = 3;

/**
 * The template check: nobody may be more than 3 blocks above the spawn point.
 *
 * Crude on purpose. It never asks how the player got there, so flying low beats it.
 */
export default function heightLimit(): Check {
  return {
    id: 'example-height-limit',
    onPacket(packet, _observed, world) {
      if (packet.type !== 'move') {
        return OK;
      }
      const height = packet.position.y - world.spawn.y;
      return height > MAX_HEIGHT
        ? flag(1, `${height.toFixed(1)} blocks above spawn, limit is ${MAX_HEIGHT}`)
        : OK;
    },
  };
}
