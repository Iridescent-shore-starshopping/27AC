import type { Cheat } from '../../src/core/cheat';
import type { GameSession } from '../../src/core/gameSession';
import { NO_INPUT, type PlayerInput } from '../../src/core/playerInput';

// All of these look towards -Z, which is towards the goal.
export const STAND = NO_INPUT;
export const WALK: PlayerInput = { ...NO_INPUT, forward: 1 };
export const JUMP: PlayerInput = { ...NO_INPUT, up: true };
export const WALK_AND_JUMP: PlayerInput = { ...NO_INPUT, forward: 1, up: true };

/** Holds the same keys for a number of ticks. */
export function hold(session: GameSession, input: PlayerInput, ticks: number, cheats: Cheat[] = []): void {
  for (let i = 0; i < ticks; i++) {
    session.tick(input, cheats);
  }
}
