import type { Check, CheckFactory } from '../core/check';
import { type Level, parseLevel } from '../core/level';

// Vite finds these files by itself, so adding a check or a level never means editing a list.
const checkFiles = import.meta.glob<CheckFactory>(['../checks/*/*.ts', '../examples/*.ts'], {
  eager: true,
  import: 'default',
});
const levelFiles = import.meta.glob<string>('../levels/*.level', {
  eager: true,
  import: 'default',
  query: '?raw',
});

/** New instances of every check, sorted by id so that runs are repeatable. */
export function createChecks(): Check[] {
  const owners = new Map<string, string>();
  const checks = Object.entries(checkFiles).map(([file, factory]) => {
    if (typeof factory !== 'function') {
      throw new Error(`${file} must have a default export that is a function returning a check`);
    }
    const check = factory();
    const other = owners.get(check.id);
    if (other) {
      throw new Error(`Two checks share the id "${check.id}": ${other} and ${file}`);
    }
    owners.set(check.id, file);
    return check;
  });
  return checks.sort((a, b) => (a.id < b.id ? -1 : 1));
}

/** Loads `src/levels/<id>.level`. */
export function loadLevel(id: string): Level {
  const text = levelFiles[`../levels/${id}.level`];
  if (text === undefined) {
    throw new Error(`No such level: ${id}`);
  }
  return parseLevel(text);
}
