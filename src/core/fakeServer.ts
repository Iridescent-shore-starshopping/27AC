import { type Check, HISTORY_LENGTH, type ObservedMove, type PlayerState } from './check';
import type { Packet } from './packet';
import { isFiniteVec3, type Vec3 } from './vec3';
import type { WorldView } from './world';

/** A check caught something. */
export interface Flag {
  readonly serverTick: number;
  readonly checkId: string;
  readonly suspicion: number;
  readonly reason: string;
}

/** An emulated server. It knows the map and the packets it received, and nothing else. */
export class FakeServer {
  readonly #world: WorldView;
  readonly #checks: readonly Check[];
  readonly #flags: Flag[] = [];
  readonly #recentMoves: ObservedMove[] = [];
  #tick = 0;
  #position: Vec3;

  constructor(world: WorldView, checks: readonly Check[]) {
    this.#world = world;
    this.#checks = checks;
    this.#position = world.spawn;
  }

  /** Advances the server's own clock by one tick. */
  tick(): void {
    this.#tick++;
  }

  receive(sent: Packet): void {
    // Frozen copies, so that one check cannot change what the next one sees.
    const packet = freezePacket(sent);
    const observed: PlayerState = Object.freeze({
      serverTick: this.#tick,
      position: this.#position,
      recentMoves: Object.freeze([...this.#recentMoves]),
    });
    for (const check of this.#checks) {
      const verdict = check.onPacket(packet, observed, this.#world);
      if (!verdict.ok) {
        this.#flags.push({
          serverTick: this.#tick,
          checkId: check.id,
          suspicion: verdict.suspicion,
          reason: verdict.reason,
        });
      }
    }
    // A position that is not a number would break every later calculation, so it is never stored.
    if (packet.type === 'move' && isFiniteVec3(packet.position)) {
      this.#position = packet.position;
      this.#recentMoves.push(Object.freeze({ serverTick: this.#tick, packet }));
      if (this.#recentMoves.length > HISTORY_LENGTH) {
        this.#recentMoves.shift();
      }
    }
  }

  /** Where the server believes the player is. */
  get position(): Vec3 {
    return this.#position;
  }

  get flags(): readonly Flag[] {
    return this.#flags;
  }
}

function freezePacket(packet: Packet): Packet {
  switch (packet.type) {
    case 'move':
      return Object.freeze({ ...packet, position: Object.freeze({ ...packet.position }) });
    case 'placeBlock':
      return Object.freeze({ ...packet, pos: Object.freeze({ ...packet.pos }) });
    case 'attack':
      return Object.freeze({ ...packet });
  }
}
