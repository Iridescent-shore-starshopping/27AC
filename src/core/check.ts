import type { MovePacket, Packet } from './packet';
import type { Vec3 } from './vec3';
import type { WorldView } from './world';

/** One anticheat rule. Checks must be deterministic: no clocks, no randomness, no network. */
export interface Check {
  /** A short unique name such as `speed`. */
  readonly id: string;
  /**
   * Judges one packet.
   *
   * @param packet what the client claims
   * @param observed what the server knew just before this packet arrived
   * @param world the map, read-only
   */
  onPacket(packet: Packet, observed: Readonly<PlayerState>, world: WorldView): Verdict;
}

/**
 * What every check file exports as its default. It is called once per run, so a check can keep its
 * own history in local variables.
 */
export type CheckFactory = () => Check;

export type Verdict =
  | { readonly ok: true }
  | {
      readonly ok: false;
      /** How sure the check is. 1 is an ordinary flag. */
      readonly suspicion: number;
      /** Shown to the player, so write it for a human. */
      readonly reason: string;
    };

export const OK: Verdict = Object.freeze({ ok: true });

export function flag(suspicion: number, reason: string): Verdict {
  if (!(suspicion > 0 && Number.isFinite(suspicion))) {
    throw new Error(`suspicion must be a positive number, got ${suspicion}`);
  }
  if (reason.trim() === '') {
    throw new Error('a flag needs a reason the player can read');
  }
  return { ok: false, suspicion, reason };
}

/** What the server has observed about the player so far. */
export interface PlayerState {
  /** The server's own clock, which a client cannot influence. */
  readonly serverTick: number;
  /** The last position the server accepted. */
  readonly position: Vec3;
  /** The latest accepted moves, oldest first, at most `HISTORY_LENGTH`. */
  readonly recentMoves: readonly ObservedMove[];
}

export interface ObservedMove {
  readonly serverTick: number;
  readonly packet: MovePacket;
}

/** Five seconds of moves from an honest client. */
export const HISTORY_LENGTH = 100;
