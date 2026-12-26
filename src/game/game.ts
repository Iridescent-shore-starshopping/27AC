import { fly } from '../cheats/fly';
import { GameSession } from '../core/gameSession';
import { TICKS_PER_SECOND } from '../core/physicsConstants';
import { add, scale, subtract, type Vec3 } from '../core/vec3';
import { createChecks, loadLevel } from './content';
import { Controls } from './controls';
import { element, Hud } from './hud';
import { WorldRenderer } from './worldRenderer';

const TICK_SECONDS = 1 / TICKS_PER_SECOND;
const MAX_FRAME_SECONDS = 0.25;

/** Connects the keyboard and mouse to a session that runs at 20 ticks per second, and draws it. */
export class Game {
  readonly #level = loadLevel('gap');
  readonly #controls = new Controls(element('view'));
  readonly #renderer = new WorldRenderer(element<HTMLCanvasElement>('view'), this.#level.world);
  readonly #hud = new Hud();
  #session!: GameSession;
  #flyOn = false;
  #previousPosition!: Vec3;
  #unspentSeconds = 0;
  #lastFrame = 0;

  start(): void {
    this.#controls.onPress = (code) => this.#press(code);
    this.#controls.onPlayingChange = (playing) => {
      element('pause').hidden = playing;
    };
    element('play').addEventListener('click', () => this.#controls.play());
    this.#restart();
    requestAnimationFrame((time) => this.#frame(time));
  }

  #restart(): void {
    const checks = createChecks();
    this.#session = new GameSession(this.#level, checks);
    this.#previousPosition = this.#session.motion.position;
    this.#flyOn = false;
    this.#unspentSeconds = 0;
    this.#controls.lookForward();
    this.#hud.reset(this.#level.name, checks.map((check) => check.id));
  }

  #press(code: string): void {
    if (code === 'KeyR') {
      this.#restart();
    } else if (code === 'KeyF' && this.#session.status === 'running') {
      this.#flyOn = !this.#flyOn;
    }
  }

  #frame(time: number): void {
    // After a long freeze the game slows down instead of racing to catch up.
    const elapsed = Math.min((time - this.#lastFrame) / 1000, MAX_FRAME_SECONDS);
    this.#lastFrame = time;
    if (this.#controls.playing) {
      this.#runTicks(elapsed);
    }

    const position = this.#session.motion.position;
    const blend = this.#session.status === 'running' ? this.#unspentSeconds / TICK_SECONDS : 1;
    const feet = add(this.#previousPosition, scale(subtract(position, this.#previousPosition), blend));
    this.#renderer.render(feet, this.#controls.yaw, this.#controls.pitch);
    this.#hud.update(this.#session, position.y - this.#level.world.spawn.y, fly.name, this.#flyOn);
    requestAnimationFrame((next) => this.#frame(next));
  }

  #runTicks(elapsed: number): void {
    this.#unspentSeconds += elapsed;
    while (this.#unspentSeconds >= TICK_SECONDS) {
      this.#unspentSeconds -= TICK_SECONDS;
      this.#previousPosition = this.#session.motion.position;
      this.#session.tick(this.#controls.read(), this.#flyOn ? [fly] : []);
    }
  }
}
