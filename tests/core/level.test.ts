import { expect, test } from 'vitest';
import { parseLevel } from '../../src/core/level';
import { vec3 } from '../../src/core/vec3';

test('reads a map', () => {
  const level = parseLevel('name My level\nspawn 0 1 0\n# floor\nfill stone 1 0 1 0 0 0\r\nfill goal 5 0 5 5 0 5');
  expect(level.name).toBe('My level');
  expect(level.world.blocks()).toHaveLength(5);
  expect(level.world.blockAt(vec3(5, 0, 5))).toBe('goal');
});

test('names the broken line', () => {
  expect(() => parseLevel('name x\nspawn 0 1 0\nfill cheese 0 0 0 1 1 1')).toThrow('line 3');
  expect(() => parseLevel('name x\nspawn 0 one 0')).toThrow('line 2');
});

test('a level needs a goal', () => {
  expect(() => parseLevel('name x\nspawn 0 1 0')).toThrow('goal');
});
