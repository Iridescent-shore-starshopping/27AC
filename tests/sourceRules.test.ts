import { describe, expect, test } from 'vitest';

// Contributed code runs in players' browsers, so CI rejects anything that could reach outside the
// game. This catches accidents and obvious abuse. It does not replace reading the code in review.

const ANYWHERE = [
  'fetch', 'XMLHttpRequest', 'WebSocket', 'WebTransport', 'EventSource', 'RTCPeerConnection', 'sendBeacon',
  'importScripts', 'Worker', 'SharedWorker', 'serviceWorker', 'eval', 'Function', 'innerHTML', 'outerHTML',
  'insertAdjacentHTML', 'document.write', 'localStorage', 'sessionStorage', 'indexedDB', 'cookie',
];

/** Everything outside `src/game` must also be deterministic and must not know about the browser. */
const OUTSIDE_THE_GAME_WINDOW = [
  'window', 'document', 'globalThis', 'self', 'navigator', 'location', 'process', 'require', 'constructor.constructor',
  'Math.random', 'Date', 'performance', 'setTimeout', 'setInterval', 'queueMicrotask', 'crypto',
];

const sources = import.meta.glob<string>('../src/**/*.ts', { eager: true, import: 'default', query: '?raw' });

const withoutComments = (code: string) => code.replace(/\/\*[\s\S]*?\*\//g, '').replace(/(^|\s)\/\/.*$/gm, '');

function findForbidden(code: string, words: string[]): string[] {
  return words.filter((word) => new RegExp(`(?<![\\w$])${word.replaceAll('.', '\\s*\\.\\s*')}(?![\\w$])`).test(code));
}

const importsOf = (code: string) =>
  [...code.matchAll(/(?:\bfrom|\bimport)\s*['"]([^'"]+)['"]/g)].map((match) => match[1]!);

/** Lists what is wrong with one file. */
function problems(file: string, source: string): string[] {
  const code = withoutComments(source);
  const inGame = file.includes('/src/game/');
  const found = findForbidden(code, inGame ? ANYWHERE : [...ANYWHERE, ...OUTSIDE_THE_GAME_WINDOW]);
  if (/\bimport\s*\(/.test(code)) {
    found.push('import()');
  }
  for (const path of importsOf(code)) {
    if (inGame ? !path.startsWith('.') && path !== 'three' : !path.startsWith('.')) {
      found.push(`import of ${path}`);
    }
    if (/\/src\/(checks|examples)\//.test(file) && !/^(\.\.\/)+core\/(check|packet|physicsConstants|vec3|world)$/.test(path)) {
      found.push(`import of ${path} (checks may use core/check, packet, physicsConstants, vec3 and world)`);
    }
    if (/\/src\/core\//.test(file) && !/^\.\/\w+$/.test(path)) {
      found.push(`import of ${path} (core only depends on core)`);
    }
  }
  return found;
}

describe('source files stay inside the sandbox', () => {
  test.each(Object.entries(sources))('%s', (file, source) => {
    expect(problems(file.replace('..', ''), source)).toEqual([]);
  });
});

describe('the sandbox rules catch', () => {
  const CHECK = '/src/checks/movement/x.ts';
  test.each([
    ['a network call', CHECK, "fetch('https://example.com')"],
    ['eval', CHECK, "eval('1')"],
    ['randomness', CHECK, 'const x = Math.random();'],
    ['clocks', '/src/core/x.ts', 'const x = Date.now();'],
    ['the browser', CHECK, 'window.name'],
    ['new packages', CHECK, "import x from 'left-pad';"],
    ['code loaded later', CHECK, "import('./other')"],
    ['peeking at the client', CHECK, "import { Client } from '../../core/client';"],
    ['peeking at the cheats', CHECK, "import { fly } from '../../cheats/fly';"],
    ['network calls in the game window', '/src/game/x.ts', 'new WebSocket(url)'],
  ])('%s', (_name, file, source) => {
    expect(problems(file, source)).not.toEqual([]);
  });

  test('but not words inside comments', () => {
    expect(problems(CHECK, '// fetch the window\n/* eval */ const ok = 1;')).toEqual([]);
  });
});
