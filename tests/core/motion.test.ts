import { beforeEach, expect, test } from 'vitest';
import { Client } from '../../src/core/client';
import type { PlayerInput } from '../../src/core/playerInput';
import { horizontalDistance, vec3 } from '../../src/core/vec3';
import { World } from '../../src/core/world';
import { JUMP, STAND, WALK } from '../support/play';

let world: World;
let client: Client;

beforeEach(() => {
  world = new World(vec3(0.5, 1, 0.5));
  for (let x = -10; x <= 10; x++) {
    for (let z = -10; z <= 10; z++) {
      world.setBlock(vec3(x, 0, z), 'stone');
    }
  }
  client = new Client(world.readOnly());
});

function hold(input: PlayerInput, ticks: number): void {
  for (let i = 0; i < ticks; i++) {
    client.tick(input, []);
  }
}

test('standing still stays on the ground', () => {
  hold(STAND, 50);
  expect(client.motion.position.y).toBeCloseTo(1, 9);
  expect(client.motion.onGround).toBe(true);
});

test('a jump rises about one and a quarter blocks and lands', () => {
  let highest = 0;
  hold(JUMP, 1);
  expect(client.motion.onGround).toBe(false);
  for (let i = 0; i < 20; i++) {
    hold(STAND, 1);
    highest = Math.max(highest, client.motion.position.y - 1);
  }
  expect(highest).toBeCloseTo(1.25, 2);
  expect(client.motion.position.y).toBeCloseTo(1, 9);
});

test('walking follows the view direction', () => {
  hold(WALK, 10);
  expect(client.motion.position.z).toBeCloseTo(0.5 - 2.15, 6);
  hold({ ...WALK, yaw: Math.PI / 2 }, 10);
  expect(client.motion.position.x).toBeCloseTo(0.5 + 2.15, 6);
});

test('diagonal walking is not faster', () => {
  hold({ ...WALK, strafe: 1 }, 10);
  expect(horizontalDistance(client.motion.position, world.spawn)).toBeCloseTo(2.15, 6);
});

test('walls stop the player, who can still slide along them', () => {
  for (let x = -10; x <= 10; x++) {
    world.setBlock(vec3(x, 1, -3), 'stone');
  }
  hold({ ...WALK, strafe: 1 }, 30);
  // The wall's near face is at z = -2 and the player is 0.6 wide.
  expect(client.motion.position.z).toBeCloseTo(-1.7, 6);
  expect(client.motion.position.x).toBeGreaterThan(3);
});

test('ceilings stop a jump', () => {
  world.setBlock(vec3(0, 3, 0), 'stone');
  hold(JUMP, 1);
  expect(client.motion.position.y).toBeCloseTo(1.2, 6);
});
