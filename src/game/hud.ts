import type { GameSession } from '../core/gameSession';
import { TICKS_PER_SECOND } from '../core/physicsConstants';

/** Finds an element that `index.html` is known to contain. */
export function element<T extends HTMLElement = HTMLElement>(id: string): T {
  const found = document.getElementById(id);
  if (!found) {
    throw new Error(`index.html has no element with id "${id}"`);
  }
  return found as T;
}

/** The text on top of the world. Only ever writes plain text, never HTML. */
export class Hud {
  readonly #stats = element('stats');
  readonly #cheat = element('cheat');
  readonly #checkList = element('check-list');
  readonly #banner = element('banner');
  readonly #checkItems = new Map<string, HTMLLIElement>();

  reset(levelName: string, checkIds: string[]): void {
    element('level').textContent = levelName;
    this.#checkItems.clear();
    for (const id of checkIds) {
      const item = document.createElement('li');
      item.textContent = id;
      this.#checkItems.set(id, item);
    }
    this.#checkList.replaceChildren(...this.#checkItems.values());
  }

  update(session: GameSession, height: number, cheatName: string, cheatOn: boolean): void {
    this.#stats.textContent = `Height ${height.toFixed(1)}   Time ${(session.ticks / TICKS_PER_SECOND).toFixed(1)} s`;
    this.#cheat.textContent = `${cheatName} cheat ${cheatOn ? 'ON' : 'OFF'}`;
    this.#cheat.classList.toggle('on', cheatOn);
    for (const flag of session.flags) {
      this.#checkItems.get(flag.checkId)?.classList.add('flagged');
    }
    this.#updateBanner(session);
  }

  #updateBanner(session: GameSession): void {
    this.#banner.hidden = session.status === 'running';
    this.#banner.className = session.status;
    const [title, detail] = bannerText(session);
    element('banner-title').textContent = title;
    element('banner-detail').textContent = detail;
  }
}

function bannerText(session: GameSession): [title: string, detail: string] {
  switch (session.status) {
    case 'running':
      return ['', ''];
    case 'flagged': {
      const [first] = session.flags;
      return ['FLAGGED', first ? `${first.checkId}: ${first.reason}` : ''];
    }
    case 'fell':
      return ['YOU FELL', "Legit jumps can't cross this. Try the fly cheat."];
    case 'won':
      return ['YOU MADE IT', 'The anticheat saw nothing. Think you can patch it? Send a PR.'];
  }
}
