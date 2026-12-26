import type { PlayerInput } from '../core/playerInput';

const MOUSE_SENSITIVITY = 0.0025;
const MAX_PITCH = (89 * Math.PI) / 180;
const GAME_KEYS = new Set(['KeyW', 'KeyA', 'KeyS', 'KeyD', 'Space', 'ShiftLeft', 'KeyF', 'KeyR']);

/** Keyboard and mouse. Uses key positions, so WASD works on every keyboard layout. */
export class Controls {
  readonly #canvas: HTMLElement;
  readonly #held = new Set<string>();
  #yaw = 0;
  #pitch = 0;
  #playing = false;

  onPress: (code: string) => void = () => {};
  onPlayingChange: (playing: boolean) => void = () => {};

  constructor(canvas: HTMLElement) {
    this.#canvas = canvas;
    window.addEventListener('keydown', (event) => this.#keyDown(event));
    window.addEventListener('keyup', (event) => this.#held.delete(event.code));
    window.addEventListener('blur', () => this.#setPlaying(false));
    canvas.addEventListener('click', () => this.play());
    document.addEventListener('mousemove', (event) => this.#look(event));
    document.addEventListener('pointerlockchange', () => {
      if (!this.#locked) {
        this.#setPlaying(false);
      }
    });
  }

  get playing(): boolean {
    return this.#playing;
  }

  get yaw(): number {
    return this.#yaw;
  }

  get pitch(): number {
    return this.#pitch;
  }

  play(): void {
    this.#setPlaying(true);
    if (!this.#locked) {
      // Browsers refuse this right after Esc. The game still runs, and the next click tries again.
      Promise.resolve(this.#canvas.requestPointerLock()).catch(() => {});
    }
  }

  lookForward(): void {
    this.#yaw = 0;
    this.#pitch = 0;
  }

  read(): PlayerInput {
    return {
      forward: this.#axis('KeyW', 'KeyS'),
      strafe: this.#axis('KeyD', 'KeyA'),
      up: this.#held.has('Space'),
      down: this.#held.has('ShiftLeft'),
      yaw: this.#yaw,
      pitch: this.#pitch,
    };
  }

  get #locked(): boolean {
    return document.pointerLockElement === this.#canvas;
  }

  #axis(positive: string, negative: string): number {
    return Number(this.#held.has(positive)) - Number(this.#held.has(negative));
  }

  #keyDown(event: KeyboardEvent): void {
    if (!this.#playing) {
      return;
    }
    if (event.code === 'Escape') {
      this.#setPlaying(false);
      return;
    }
    // Leave browser shortcuts such as Ctrl+R alone.
    if (!GAME_KEYS.has(event.code) || event.ctrlKey || event.metaKey || event.altKey) {
      return;
    }
    event.preventDefault();
    this.#held.add(event.code);
    if (!event.repeat) {
      this.onPress(event.code);
    }
  }

  #look(event: MouseEvent): void {
    if (this.#playing && this.#locked) {
      this.#yaw += event.movementX * MOUSE_SENSITIVITY;
      const pitch = this.#pitch - event.movementY * MOUSE_SENSITIVITY;
      this.#pitch = Math.max(-MAX_PITCH, Math.min(MAX_PITCH, pitch));
    }
  }

  #setPlaying(playing: boolean): void {
    if (this.#playing === playing) {
      return;
    }
    this.#playing = playing;
    this.#held.clear();
    if (!playing && this.#locked) {
      document.exitPointerLock();
    }
    this.onPlayingChange(playing);
  }
}
