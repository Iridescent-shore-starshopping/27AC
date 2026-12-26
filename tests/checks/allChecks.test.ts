import { expect, test } from 'vitest';
import { fly } from '../../src/cheats/fly';
import { GameSession } from '../../src/core/gameSession';
import { createChecks, loadLevel } from '../../src/game/content';
import { hold, JUMP, STAND, WALK_AND_JUMP } from '../support/play';

// Rules that every check has to follow, including ones added later.

test('checks are discovered without a list', () => {
  const ids = createChecks().map((check) => check.id);
  expect(ids).toContain('example-height-limit');
  expect(ids).toContain('starter-move-distance');
  expect(ids).toEqual([...ids].sort());
});

test('legit play is never flagged', () => {
  const session = new GameSession(loadLevel('gap'), createChecks());
  hold(session, STAND, 20);
  hold(session, JUMP, 60);
  hold(session, WALK_AND_JUMP, 200);
  expect(session.flags).toEqual([]);
  expect(session.status).toBe('fell');
});

test('the same inputs give the same verdicts twice', () => {
  const run = () => {
    const session = new GameSession(loadLevel('gap'), createChecks());
    hold(session, WALK_AND_JUMP, 30);
    hold(session, JUMP, 40, [fly]);
    return { flags: session.flags, ticks: session.ticks, position: session.motion.position };
  };
  const first = run();
  expect(first.flags.length).toBeGreaterThan(0);
  expect(run()).toEqual(first);
});
