import { vec3 } from './vec3';
import { type Block, World } from './world';

export interface Level {
  readonly name: string;
  readonly world: World;
}

const BLOCKS: readonly Block[] = ['air', 'stone', 'goal'];

/** Reads a map file. The format is described in `src/levels/README.md`. */
export function parseLevel(text: string): Level {
  let name = '';
  let world: World | undefined;

  for (const [index, rawLine] of text.split('\n').entries()) {
    const line = rawLine.trim();
    if (line === '' || line.startsWith('#')) {
      continue;
    }
    const fail = (problem: string) => new Error(`Level line ${index + 1}: ${problem}: ${line}`);
    const [command, ...words] = line.split(/\s+/);
    switch (command) {
      case 'name':
        name = words.join(' ');
        break;
      case 'spawn': {
        const [x, y, z] = words.map(Number);
        if (words.length !== 3 || !words.every((word) => Number.isFinite(Number(word)))) {
          throw fail('spawn needs three numbers');
        }
        world = new World(vec3(x!, y!, z!));
        break;
      }
      case 'fill': {
        const [blockName, ...corners] = words;
        const block = BLOCKS.find((known) => known === blockName);
        if (!world) {
          throw fail('spawn must come before the first fill');
        }
        if (!block) {
          throw fail(`unknown block, use one of ${BLOCKS.join(', ')}`);
        }
        const numbers = corners.map(Number);
        if (numbers.length !== 6 || !numbers.every(Number.isInteger)) {
          throw fail('fill needs a block and six whole numbers');
        }
        fill(world, block, numbers);
        break;
      }
      default:
        throw fail('unknown command');
    }
  }

  if (!name || !world || !world.blocks().some(({ block }) => block === 'goal')) {
    throw new Error('A level needs a name, a spawn and at least one goal block');
  }
  return { name, world };
}

function fill(world: World, block: Block, corners: number[]): void {
  const [x1, y1, z1, x2, y2, z2] = corners as [number, number, number, number, number, number];
  for (let x = Math.min(x1, x2); x <= Math.max(x1, x2); x++) {
    for (let y = Math.min(y1, y2); y <= Math.max(y1, y2); y++) {
      for (let z = Math.min(z1, z2); z <= Math.max(z1, z2); z++) {
        world.setBlock(vec3(x, y, z), block);
      }
    }
  }
}
