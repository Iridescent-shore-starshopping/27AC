import { expect, test } from 'vitest';
import { fly } from '../../src/cheats/fly';
import { GameSession } from '../../src/core/gameSession';
import heightLimit from '../../src/examples/heightLimit';
import { loadLevel } from '../../src/game/content';
import { hold, JUMP, WALK } from '../support/play';

const newSession = () => new GameSession(loadLevel('gap'), [heightLimit()]);

test('legit jumping is fine', () => {
  const session = newSession();
  hold(session, JUMP, 100);
  expect(session.status).toBe('running');
});

test('flying up is flagged with a readable reason', () => {
  const session = newSession();
  hold(session, JUMP, 40, [fly]);
  expect(session.status).toBe('flagged');
  expect(session.flags[0]).toMatchObject({
    checkId: 'example-height-limit',
    reason: expect.stringContaining('above spawn'),
  });
});

test('flying low is not noticed, the hole this check leaves open on purpose', () => {
  const session = newSession();
  hold(session, WALK, 200, [fly]);
  expect(session.status).toBe('won');
});
