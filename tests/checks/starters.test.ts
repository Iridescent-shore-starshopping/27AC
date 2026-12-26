import { expect, test } from 'vitest';
import starterPlaceDistance from '../../src/checks/blocks/starterPlaceDistance';
import starterAttackDistance from '../../src/checks/combat/starterAttackDistance';
import starterMoveDistance from '../../src/checks/movement/starterMoveDistance';
import starterFiniteNumbers from '../../src/checks/network/starterFiniteNumbers';
import { vec3 } from '../../src/core/vec3';
import { emptyWorld, moveTo, runCheck } from '../support/runCheck';

test('move distance', () => {
  expect(runCheck(starterMoveDistance(), emptyWorld(), [moveTo(0.215, 0, 0), moveTo(0.43, 0, 0)])).toHaveLength(0);
  expect(runCheck(starterMoveDistance(), emptyWorld(), [moveTo(0.215, 0, 0), moveTo(5, 0, 0)])).toHaveLength(1);
});

test('attack distance', () => {
  const world = emptyWorld();
  world.setTarget(1, vec3(2, 0, 0));
  world.setTarget(2, vec3(20, 0, 0));
  const flagsFor = (targetId: number) => runCheck(starterAttackDistance(), world, [{ type: 'attack', targetId }]);
  expect(flagsFor(1)).toHaveLength(0);
  expect(flagsFor(2)).toHaveLength(1);
  expect(flagsFor(99)).toHaveLength(1);
});

test('place distance', () => {
  const flagsFor = (x: number) =>
    runCheck(starterPlaceDistance(), emptyWorld(), [{ type: 'placeBlock', pos: vec3(x, 0, 0) }]);
  expect(flagsFor(2)).toHaveLength(0);
  expect(flagsFor(20)).toHaveLength(1);
});

test('finite numbers', () => {
  expect(runCheck(starterFiniteNumbers(), emptyWorld(), [moveTo(1, 2, 3)])).toHaveLength(0);
  expect(runCheck(starterFiniteNumbers(), emptyWorld(), [moveTo(Number.NaN, 0, 0)])).toHaveLength(1);
  expect(runCheck(starterFiniteNumbers(), emptyWorld(), [{ ...moveTo(0, 0, 0), yaw: Infinity }])).toHaveLength(1);
});
