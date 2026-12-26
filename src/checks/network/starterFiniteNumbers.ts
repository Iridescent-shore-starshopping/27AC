import { type Check, flag, OK } from '../../core/check';
import { isFiniteVec3 } from '../../core/vec3';

/**
 * Starter rule: positions and view angles must be real numbers, not NaN or infinity.
 *
 * Known holes: impossible angles, too many packets and packets in the wrong order all pass.
 */
export default function starterFiniteNumbers(): Check {
  return {
    id: 'starter-finite-numbers',
    onPacket(packet) {
      if (packet.type !== 'move') {
        return OK;
      }
      return isFiniteVec3(packet.position) && Number.isFinite(packet.yaw) && Number.isFinite(packet.pitch)
        ? OK
        : flag(1, 'sent a position or angle that is not a number');
    },
  };
}
