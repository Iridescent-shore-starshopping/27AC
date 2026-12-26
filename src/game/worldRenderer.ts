import {
  BoxGeometry, Color, DirectionalLight, HemisphereLight, InstancedMesh, Matrix4, MeshLambertMaterial,
  PerspectiveCamera, Scene, WebGLRenderer,
} from 'three';
import { EYE_HEIGHT } from '../core/physicsConstants';
import type { Vec3 } from '../core/vec3';
import { type Block, blockCenter, type BlockPos, type World } from '../core/world';

/** Draws the map as plain coloured cubes, seen through the player's eyes. */
export class WorldRenderer {
  readonly #canvas: HTMLCanvasElement;
  readonly #renderer: WebGLRenderer;
  readonly #scene = new Scene();
  readonly #camera = new PerspectiveCamera(75, 1, 0.05, 200);

  constructor(canvas: HTMLCanvasElement, world: World) {
    this.#canvas = canvas;
    this.#renderer = new WebGLRenderer({ canvas, antialias: true });
    this.#camera.rotation.order = 'YXZ';
    this.#scene.background = new Color('#87b8e0');
    this.#scene.add(new HemisphereLight('#ffffff', '#6a6f80', 2.2));
    const sun = new DirectionalLight('#fff6e0', 1.6);
    sun.position.set(0.5, 1, 0.3);
    this.#scene.add(sun);
    this.#addBlocks(world);
  }

  #addBlocks(world: World): void {
    const byColor = new Map<string, BlockPos[]>();
    for (const { pos, block } of world.blocks()) {
      const color = blockColor(pos, block);
      byColor.set(color, [...(byColor.get(color) ?? []), pos]);
    }
    const cube = new BoxGeometry(1, 1, 1);
    for (const [color, positions] of byColor) {
      const mesh = new InstancedMesh(cube, new MeshLambertMaterial({ color }), positions.length);
      positions.forEach((pos, index) => {
        const center = blockCenter(pos);
        mesh.setMatrixAt(index, new Matrix4().makeTranslation(center.x, center.y, center.z));
      });
      this.#scene.add(mesh);
    }
  }

  render(feet: Vec3, yaw: number, pitch: number): void {
    this.#fitToWindow();
    this.#camera.position.set(feet.x, feet.y + EYE_HEIGHT, feet.z);
    // Three.js turns left for positive angles; the game turns right.
    this.#camera.rotation.set(pitch, -yaw, 0);
    this.#renderer.render(this.#scene, this.#camera);
  }

  #fitToWindow(): void {
    const ratio = Math.min(window.devicePixelRatio, 2);
    const { clientWidth: width, clientHeight: height } = this.#canvas;
    if (this.#canvas.width === Math.floor(width * ratio) && this.#canvas.height === Math.floor(height * ratio)) {
      return;
    }
    this.#renderer.setPixelRatio(ratio);
    this.#renderer.setSize(width, height, false);
    this.#camera.aspect = width / Math.max(height, 1);
    this.#camera.updateProjectionMatrix();
  }
}

/** Neighbouring blocks alternate between two shades so that single blocks are easy to count. */
function blockColor(pos: BlockPos, block: Block): string {
  const dark = (pos.x + pos.y + pos.z) % 2 === 0;
  if (block === 'goal') {
    return dark ? '#2fae5a' : '#3cc96b';
  }
  return dark ? '#7d8594' : '#8e96a5';
}
