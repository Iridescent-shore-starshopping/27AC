import type { Check } from '../../src/core/check';
import { FakeServer, type Flag } from '../../src/core/fakeServer';
import type { MovePacket, Packet } from '../../src/core/packet';
import { vec3 } from '../../src/core/vec3';
import { World } from '../../src/core/world';

/** An empty world whose spawn is at (0, 0, 0). */
export const emptyWorld = (): World => new World(vec3(0, 0, 0));

export const moveTo = (x: number, y: number, z: number): MovePacket => ({
  type: 'move', position: vec3(x, y, z), yaw: 0, pitch: 0, onGround: false,
});

/** Feeds packets to a single check, one per tick, through the real fake server. */
export function runCheck(check: Check, world: World, packets: Packet[]): readonly Flag[] {
  const server = new FakeServer(world.readOnly(), [check]);
  for (const packet of packets) {
    server.tick();
    server.receive(packet);
  }
  return server.flags;
}
