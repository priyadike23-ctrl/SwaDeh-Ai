import * as THREE from 'three';

export interface ProceduralAnatomyTextures {
  muscleBump: THREE.CanvasTexture;
  muscleMap: THREE.CanvasTexture;
  boneBump: THREE.CanvasTexture;
  brainBump: THREE.CanvasTexture;
  lungBump: THREE.CanvasTexture;
  dispose: () => void;
}

function makeCanvas(w: number, h: number): [HTMLCanvasElement, CanvasRenderingContext2D] {
  const canvas = document.createElement('canvas');
  canvas.width = w;
  canvas.height = h;
  const ctx = canvas.getContext('2d')!;
  return [canvas, ctx];
}

function configureRepeat(
  tex: THREE.CanvasTexture,
  repeatX: number,
  repeatY: number,
  isColor: boolean,
  anisotropy: number
): THREE.CanvasTexture {
  tex.wrapS = THREE.RepeatWrapping;
  tex.wrapT = THREE.RepeatWrapping;
  tex.repeat.set(repeatX, repeatY);
  tex.colorSpace = isColor ? THREE.SRGBColorSpace : THREE.NoColorSpace;
  tex.anisotropy = Math.max(1, anisotropy);
  tex.needsUpdate = true;
  return tex;
}

/**
 * Generates lightweight procedural PBR textures for organic anatomical realism
 * (muscle striations, trabecular bone grain, cortical brain folds, lung lobules)
 * with zero external asset requests or 404 risk.
 */
export function createAnatomyTextures(maxAnisotropy = 4): ProceduralAnatomyTextures {
  // 1. Muscle striated fiber multiplier (neutral bright white-rose so material.color * map stays rich terracotta red) + high-contrast bump
  const [mCanvas, mCtx] = makeCanvas(256, 256);
  const [mbCanvas, mbCtx] = makeCanvas(256, 256);

  mCtx.fillStyle = '#f2ecea';
  mCtx.fillRect(0, 0, 256, 256);
  mbCtx.fillStyle = '#808080';
  mbCtx.fillRect(0, 0, 256, 256);

  for (let x = 0; x < 256; x += 2) {
    const wave = Math.sin(x * 0.28) * 0.5 + 0.5;
    const fine = Math.sin(x * 0.92 + 0.6) * 0.5 + 0.5;
    const blend = wave * 0.72 + fine * 0.28;
    const jitter = ((x * 13) % 15) - 7;
    const r = Math.min(255, Math.max(175, Math.round(196 + blend * 59 + jitter)));
    const g = Math.min(255, Math.max(158, Math.round(176 + blend * 68 + jitter * 0.8)));
    const b = Math.min(255, Math.max(152, Math.round(170 + blend * 68 + jitter * 0.8)));
    mCtx.fillStyle = `rgb(${r},${g},${b})`;
    mCtx.fillRect(x, 0, 2, 256);

    const bVal = Math.min(255, Math.max(30, Math.round(48 + blend * 172)));
    mbCtx.fillStyle = `rgb(${bVal},${bVal},${bVal})`;
    mbCtx.fillRect(x, 0, 2, 256);
  }

  // Subtle aponeurosis / tendon fascia streaks (pale ivory highlights)
  mCtx.strokeStyle = 'rgba(255, 248, 242, 0.52)';
  mCtx.lineWidth = 2.5;
  for (let i = 0; i < 12; i++) {
    const x = (i * 23) % 256;
    mCtx.beginPath();
    mCtx.moveTo(x, 0);
    mCtx.bezierCurveTo(x + 7, 88, x - 6, 172, x + 3, 256);
    mCtx.stroke();
  }

  // Subtle deeper muscle bundle dividers
  mCtx.strokeStyle = 'rgba(135, 92, 86, 0.26)';
  mCtx.lineWidth = 2;
  for (let i = 0; i < 8; i++) {
    const x = (i * 32 + 12) % 256;
    mCtx.beginPath();
    mCtx.moveTo(x, 0);
    mCtx.bezierCurveTo(x - 4, 86, x + 5, 170, x, 256);
    mCtx.stroke();
  }

  // 2. Bone subtle trabecular grain bump
  const [bnCanvas, bnCtx] = makeCanvas(128, 128);
  bnCtx.fillStyle = '#888888';
  bnCtx.fillRect(0, 0, 128, 128);
  for (let i = 0; i < 900; i++) {
    const x = (i * 73) % 128;
    const y = (i * 41) % 128;
    const r = 1 + (i % 3);
    const v = 100 + ((i * 29) % 60);
    bnCtx.fillStyle = `rgb(${v},${v},${v})`;
    bnCtx.fillRect(x, y, r, r + 1);
  }

  // 3. Brain cortical gyri/sulci bump
  const [brCanvas, brCtx] = makeCanvas(256, 256);
  brCtx.fillStyle = '#606060';
  brCtx.fillRect(0, 0, 256, 256);
  brCtx.strokeStyle = '#dcdcdc';
  brCtx.lineWidth = 10;
  brCtx.lineCap = 'round';
  for (let y = 12; y < 256; y += 22) {
    brCtx.beginPath();
    for (let x = 0; x <= 256; x += 16) {
      const dy = Math.sin(x * 0.06 + y * 0.1) * 7;
      if (x === 0) brCtx.moveTo(x, y + dy);
      else brCtx.lineTo(x, y + dy);
    }
    brCtx.stroke();
  }
  brCtx.strokeStyle = '#2d2d2d';
  brCtx.lineWidth = 3.5;
  for (let y = 23; y < 256; y += 22) {
    brCtx.beginPath();
    for (let x = 0; x <= 256; x += 16) {
      const dy = Math.cos(x * 0.06 + y * 0.09) * 6;
      if (x === 0) brCtx.moveTo(x, y + dy);
      else brCtx.lineTo(x, y + dy);
    }
    brCtx.stroke();
  }

  // 4. Lung spongy lobule texture bump
  const [lgCanvas, lgCtx] = makeCanvas(128, 128);
  lgCtx.fillStyle = '#909090';
  lgCtx.fillRect(0, 0, 128, 128);
  lgCtx.strokeStyle = '#525252';
  lgCtx.lineWidth = 1.6;
  for (let y = 0; y < 128; y += 16) {
    for (let x = 0; x < 128; x += 16) {
      const ox = (y % 32 === 0 ? 0 : 8) + x;
      lgCtx.beginPath();
      lgCtx.arc(ox, y, 7, 0, Math.PI * 2);
      lgCtx.stroke();
    }
  }

  const muscleMap = configureRepeat(new THREE.CanvasTexture(mCanvas), 1, 1, true, maxAnisotropy);
  const muscleBump = configureRepeat(new THREE.CanvasTexture(mbCanvas), 1, 1, false, maxAnisotropy);
  const boneBump = configureRepeat(new THREE.CanvasTexture(bnCanvas), 1, 1, false, maxAnisotropy);
  const brainBump = configureRepeat(new THREE.CanvasTexture(brCanvas), 1, 1, false, maxAnisotropy);
  const lungBump = configureRepeat(new THREE.CanvasTexture(lgCanvas), 1, 1, false, maxAnisotropy);

  return {
    muscleMap,
    muscleBump,
    boneBump,
    brainBump,
    lungBump,
    dispose: () => {
      muscleMap.dispose();
      muscleBump.dispose();
      boneBump.dispose();
      brainBump.dispose();
      lungBump.dispose();
    },
  };
}

/**
 * Generates clean, real-world-scale box-projected UV coordinates for GLB meshes
 * that ship without TEXCOORD_0 (e.g., open-anatomy-3d v0.1.0), so procedural
 * muscle striations, bone grain, cortical folds, and lung lobules render properly.
 */
export function generateBoxProjectionUVs(geometry: THREE.BufferGeometry, uvScale = 6.0): void {
  if (geometry.getAttribute('uv')) return;
  const pos = geometry.getAttribute('position');
  if (!pos) return;

  if (!geometry.getAttribute('normal')) {
    geometry.computeVertexNormals();
  }
  const norm = geometry.getAttribute('normal');
  const uvs = new Float32Array(pos.count * 2);

  for (let i = 0; i < pos.count; i++) {
    const px = pos.getX(i);
    const py = pos.getY(i);
    const pz = pos.getZ(i);

    const ax = norm ? Math.abs(norm.getX(i)) : 0;
    const ay = norm ? Math.abs(norm.getY(i)) : 0;
    const az = norm ? Math.abs(norm.getZ(i)) : 1;

    let u: number;
    let v: number;
    if (ax >= ay && ax >= az) {
      // Side face: run vertical striations along Y
      u = pz * uvScale;
      v = py * uvScale;
    } else if (ay >= ax && ay >= az) {
      // Top/bottom face
      u = px * uvScale;
      v = pz * uvScale;
    } else {
      // Front/back face: run vertical striations along Y
      u = px * uvScale;
      v = py * uvScale;
    }

    uvs[i * 2] = u;
    uvs[i * 2 + 1] = v;
  }

  geometry.setAttribute('uv', new THREE.BufferAttribute(uvs, 2));
}
