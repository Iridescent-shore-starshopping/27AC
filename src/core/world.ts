import { type Vec3, vec3 } from './vec3';

/** Standing on a `goal` block wins the level. */
export type Block = 'air' | 'stone' | 'goal';

/** The whole-number position of one block, which fills the space up to the next whole numbers. */
export type BlockPos = Vec3;

export const blockAtPoint = (point: Vec3): BlockPos =>
  vec3(Math.floor(point.x), Math.floor(point.y), Math.floor(point.z));

export const blockCenter = (pos: BlockPos): Vec3 => vec3(pos.x + 0.5, pos.y + 0.5, pos.z + 0.5);

export const isSolid = (block: Block): boolean => block !== 'air';

/** Read-only view of the world. This is all a check may know about the map. */
export interface WorldView {
  /** Where the player's feet start. */
  readonly spawn: Vec3;
  /** The block at a whole-number position. Everything outside the map is air. */
  blockAt(pos: BlockPos): Block;
  /** Where the server says a combat target stands, or undefined if there is no such target. */
  targetPosition(targetId: number): Vec3 | undefined;
}

/** The editable map. Checks only ever receive its `readOnly()` view. */
export class World implements WorldView {
  readonly spawn: Vec3;
  readonly #blocks = new Map<string, { pos: BlockPos; block: Block }>();
  readonly #targets = new Map<number, Vec3>();

  constructor(spawn: Vec3) {
    this.spawn = Object.freeze({ ...spawn });
  }

  blockAt(pos: BlockPos): Block {
    return this.#blocks.get(key(pos))?.block ?? 'air';
  }

  targetPosition(targetId: number): Vec3 | undefined {
    return this.#targets.get(targetId);
  }

  setBlock(pos: BlockPos, block: Block): void {
    if (block === 'air') {
      this.#blocks.delete(key(pos));
    } else {
      this.#blocks.set(key(pos), { pos, block });
    }
  }

  setTarget(targetId: number, position: Vec3): void {
    this.#targets.set(targetId, Object.freeze({ ...position }));
  }

  /** Every block that is not air, in the order it was placed. */
  blocks(): { pos: BlockPos; block: Block }[] {
    return [...this.#blocks.values()];
  }

  /** A view without any way to change the world. */
  readOnly(): WorldView {
    return Object.freeze({
      spawn: this.spawn,
      blockAt: (pos: BlockPos) => this.blockAt(pos),
      targetPosition: (targetId: number) => this.targetPosition(targetId),
    });
  }
}

const key = (pos: BlockPos): string => `${pos.x},${pos.y},${pos.z}`;
