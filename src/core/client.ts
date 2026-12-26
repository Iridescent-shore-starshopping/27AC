import type { Cheat } from './cheat';
import { legitVelocity, type Motion, move } from './motion';
import type { MovePacket } from './packet';
import type { PlayerInput } from './playerInput';
import { vec3 } from './vec3';
import type { WorldView } from './world';

/** The player's side. The server never sees this object, only the packets it returns. */
export class Client {
  readonly #world: WorldView;
  #motion: Motion;

  constructor(world: WorldView) {
    this.#world = world;
    this.#motion = { position: world.spawn, velocity: vec3(0, 0, 0), onGround: true };
  }

  get motion(): Motion {
    return this.#motion;
  }

  /** Moves for one tick and returns what the client tells the server about it. */
  tick(input: PlayerInput, activeCheats: readonly Cheat[]): MovePacket {
    let velocity = legitVelocity(this.#motion, input);
    for (const cheat of activeCheats) {
      velocity = cheat.changeVelocity(velocity, this.#motion, input);
    }
    this.#motion = move(this.#motion, velocity, this.#world);
    return {
      type: 'move',
      position: this.#motion.position,
      yaw: input.yaw,
      pitch: input.pitch,
      onGround: this.#motion.onGround,
    };
  }
}
