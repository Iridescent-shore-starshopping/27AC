import type { Cheat } from './cheat';
import type { Check } from './check';
import { Client } from './client';
import { FakeServer, type Flag } from './fakeServer';
import type { Level } from './level';
import type { Motion } from './motion';
import type { PlayerInput } from './playerInput';
import { subtract, vec3 } from './vec3';
import { blockAtPoint, type WorldView } from './world';

export type Status = 'running' | 'flagged' | 'fell' | 'won';

const FALL_LIMIT = 20;

/** One attempt at a level. Runs without a browser, and the same inputs always give the same result. */
export class GameSession {
  readonly #world: WorldView;
  readonly #client: Client;
  readonly #server: FakeServer;
  #status: Status = 'running';
  #ticks = 0;

  constructor(level: Level, checks: readonly Check[]) {
    this.#world = level.world.readOnly();
    this.#client = new Client(this.#world);
    this.#server = new FakeServer(this.#world, checks);
  }

  /** Runs one tick. Does nothing once the attempt is over. */
  tick(input: PlayerInput, activeCheats: readonly Cheat[]): void {
    if (this.#status !== 'running') {
      return;
    }
    this.#ticks++;
    this.#server.tick();
    this.#server.receive(this.#client.tick(input, activeCheats));
    this.#status = this.#judge();
  }

  /** Only the server's knowledge decides the outcome. */
  #judge(): Status {
    if (this.#server.flags.length > 0) {
      return 'flagged';
    }
    const feet = this.#server.position;
    if (feet.y < this.#world.spawn.y - FALL_LIMIT) {
      return 'fell';
    }
    const below = blockAtPoint(subtract(feet, vec3(0, 0.01, 0)));
    return this.#world.blockAt(below) === 'goal' ? 'won' : 'running';
  }

  get status(): Status {
    return this.#status;
  }

  get ticks(): number {
    return this.#ticks;
  }

  get motion(): Motion {
    return this.#client.motion;
  }

  get flags(): readonly Flag[] {
    return this.#server.flags;
  }
}
