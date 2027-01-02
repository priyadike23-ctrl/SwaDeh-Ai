import React, { forwardRef, useEffect, useImperativeHandle, useRef, useState } from 'react';
import * as THREE from 'three';
import { OrbitControls } from 'three/addons/controls/OrbitControls.js';
import { GLTFLoader } from 'three/addons/loaders/GLTFLoader.js';
import { MeshoptDecoder } from 'three/addons/libs/meshopt_decoder.module.js';
import { RoomEnvironment } from 'three/addons/environments/RoomEnvironment.js';
import { ANATOMY_BY_KEY, ANATOMY_STRUCTURES } from 'open-anatomy-3d';
import {
  AnatomyLayer,
  AnatomySex,
  BodyRegionId,
  FourDAnimationId,
  VisualStyleMode,
} from '../data/types';
import { MESH_KEY_TO_LAYER, REGION_DEFINITIONS } from '../data/anatomyCatalog';
import { createAnatomyTextures, generateBoxProjectionUVs } from '../utils/anatomyTextures';

export interface Anatomy3DViewerHandle {
  zoomBy: (factor: number) => void;
  setView: (view: 'front' | 'back' | 'left' | 'right' | 'reset') => void;
  focusMeshKeys: (keys: string[]) => void;
  focusRegion: (regionId: BodyRegionId) => void;
  focusCustom: (target: [number, number, number], distance: number) => void;
  replay4D: () => void;
}

export interface Anatomy3DViewerProps {
  sex: AnatomySex;
  darkTheme: boolean;
  reducedMotion: boolean;
  visualStyle: VisualStyleMode;
  activeLayers: Array<Exclude<AnatomyLayer, 'organs'>>;
  skinOpacity: number;
  muscleOpacity: number;
  isolateSelected: boolean;
  autoRotate: boolean;
  selectedMeshKeys: string[];
  symptomHighlightKeys: string[];
  fourDMode: boolean;
  activeAnimation: FourDAnimationId;
  animPlaying: boolean;
  animSpeed: number;
  onSelectMeshKey: (key: string) => void;
  onLoadError?: (msg: string) => void;
}

// Reusable module-scope math objects (zero GC pressure inside animation loop)
const _v1 = new THREE.Vector3();
const _v2 = new THREE.Vector3();
const _v3 = new THREE.Vector3();
const _box = new THREE.Box3();
const _sphere = new THREE.Sphere();
const _dummy = new THREE.Object3D();
const _color = new THREE.Color();

const BODY_CENTER_Y = 0.88;
const BODY_HEIGHT = 1.72;

const detectSoftwareGl = (): boolean => {
  try {
    const probe = document.createElement('canvas');
    const gl = probe.getContext('webgl2') || probe.getContext('webgl');
    if (!gl) return true;
    const ext = gl.getExtension('WEBGL_debug_renderer_info');
    const param = ext ? ext.UNMASKED_RENDERER_WEBGL : gl.RENDERER;
    const gpu = String(gl.getParameter(param) || '');
    gl.getExtension('WEBGL_lose_context')?.loseContext();
    return /SwiftShader|llvmpipe|softpipe|Software|Basic Render/i.test(gpu);
  } catch {
    return true;
  }
};

function computeFullBodyDist(fovDeg: number, aspect: number): number {
  const halfFovV = THREE.MathUtils.degToRad(fovDeg * 0.5);
  const fitV = (BODY_HEIGHT * 0.58) / Math.tan(halfFovV);
  const halfFovH = Math.atan(Math.tan(halfFovV) * Math.max(aspect, 0.45));
  const fitH = 0.48 / Math.tan(halfFovH);
  return THREE.MathUtils.clamp(Math.max(fitV, fitH), 2.15, 3.6);
}

type BaseMatRecord = {
  material: THREE.MeshPhysicalMaterial;
  baseColor: THREE.Color;
  baseOpacity: number;
  baseTransparent: boolean;
  baseDepthWrite: boolean;
  baseRoughness: number;
  baseScale: THREE.Vector3;
  basePos: THREE.Vector3;
};

type CameraGoal = {
  pos: THREE.Vector3;
  target: THREE.Vector3;
  active: boolean;
};

function buildCirculationCurves(): {
  arteries: THREE.CatmullRomCurve3[];
  veins: THREE.CatmullRomCurve3[];
} {
  const arteries = [
    new THREE.CatmullRomCurve3([
      new THREE.Vector3(0.01, 1.24, 0.02),
      new THREE.Vector3(0.02, 1.35, 0.01),
      new THREE.Vector3(0.04, 1.46, 0.01),
      new THREE.Vector3(0.04, 1.58, 0.02),
    ]),
    new THREE.CatmullRomCurve3([
      new THREE.Vector3(0.01, 1.28, 0.01),
      new THREE.Vector3(0.11, 1.34, 0.0),
      new THREE.Vector3(0.18, 1.22, -0.01),
      new THREE.Vector3(0.22, 1.07, -0.01),
      new THREE.Vector3(0.26, 0.88, 0.02),
    ]),
    new THREE.CatmullRomCurve3([
      new THREE.Vector3(-0.01, 1.28, 0.01),
      new THREE.Vector3(-0.11, 1.34, 0.0),
      new THREE.Vector3(-0.18, 1.22, -0.01),
      new THREE.Vector3(-0.22, 1.07, -0.01),
      new THREE.Vector3(-0.26, 0.88, 0.02),
    ]),
    new THREE.CatmullRomCurve3([
      new THREE.Vector3(0.01, 1.25, -0.02),
      new THREE.Vector3(0.01, 1.05, -0.02),
      new THREE.Vector3(0.04, 0.88, -0.01),
      new THREE.Vector3(0.09, 0.65, 0.0),
      new THREE.Vector3(0.09, 0.44, -0.01),
      new THREE.Vector3(0.09, 0.08, 0.0),
    ]),
    new THREE.CatmullRomCurve3([
      new THREE.Vector3(-0.01, 1.25, -0.02),
      new THREE.Vector3(-0.01, 1.05, -0.02),
      new THREE.Vector3(-0.04, 0.88, -0.01),
      new THREE.Vector3(-0.09, 0.65, 0.0),
      new THREE.Vector3(-0.09, 0.44, -0.01),
      new THREE.Vector3(-0.09, 0.08, 0.0),
    ]),
  ];

  const veins = [
    new THREE.CatmullRomCurve3([
      new THREE.Vector3(-0.05, 1.56, 0.02),
      new THREE.Vector3(-0.05, 1.44, 0.01),
      new THREE.Vector3(-0.03, 1.32, 0.02),
      new THREE.Vector3(-0.01, 1.24, 0.03),
    ]),
    new THREE.CatmullRomCurve3([
      new THREE.Vector3(0.11, 0.08, 0.01),
      new THREE.Vector3(0.11, 0.46, 0.0),
      new THREE.Vector3(0.10, 0.72, 0.0),
      new THREE.Vector3(0.03, 0.90, -0.01),
      new THREE.Vector3(-0.02, 1.08, -0.01),
      new THREE.Vector3(-0.02, 1.23, 0.02),
    ]),
    new THREE.CatmullRomCurve3([
      new THREE.Vector3(-0.11, 0.08, 0.01),
      new THREE.Vector3(-0.11, 0.46, 0.0),
      new THREE.Vector3(-0.10, 0.72, 0.0),
      new THREE.Vector3(-0.03, 0.90, -0.01),
      new THREE.Vector3(-0.02, 1.08, -0.01),
      new THREE.Vector3(-0.02, 1.23, 0.02),
    ]),
  ];

  return { arteries, veins };
}

function buildNeuralCurves(): THREE.CatmullRomCurve3[] {
  return [
    // Brain -> Spinal cord main highway
    new THREE.CatmullRomCurve3([
      new THREE.Vector3(0, 1.62, 0.01),
      new THREE.Vector3(0, 1.52, -0.02),
      new THREE.Vector3(0, 1.42, -0.045),
      new THREE.Vector3(0, 1.24, -0.06),
      new THREE.Vector3(0, 1.06, -0.055),
      new THREE.Vector3(0, 0.92, -0.045),
    ]),
    // Cranial -> Eyes & Face
    new THREE.CatmullRomCurve3([
      new THREE.Vector3(0, 1.59, 0.0),
      new THREE.Vector3(0.03, 1.58, 0.055),
      new THREE.Vector3(0.04, 1.56, 0.09),
    ]),
    new THREE.CatmullRomCurve3([
      new THREE.Vector3(0, 1.59, 0.0),
      new THREE.Vector3(-0.03, 1.58, 0.055),
      new THREE.Vector3(-0.04, 1.56, 0.09),
    ]),
    // Cervical spine -> Left Arm / Hand
    new THREE.CatmullRomCurve3([
      new THREE.Vector3(0, 1.39, -0.04),
      new THREE.Vector3(0.11, 1.36, -0.02),
      new THREE.Vector3(0.18, 1.23, -0.01),
      new THREE.Vector3(0.22, 1.05, 0.0),
      new THREE.Vector3(0.27, 0.85, 0.02),
    ]),
    // Cervical spine -> Right Arm / Hand
    new THREE.CatmullRomCurve3([
      new THREE.Vector3(0, 1.39, -0.04),
      new THREE.Vector3(-0.11, 1.36, -0.02),
      new THREE.Vector3(-0.18, 1.23, -0.01),
      new THREE.Vector3(-0.22, 1.05, 0.0),
      new THREE.Vector3(-0.27, 0.85, 0.02),
    ]),
    // Lumbar spine -> Left Leg / Foot
    new THREE.CatmullRomCurve3([
      new THREE.Vector3(0, 0.94, -0.045),
      new THREE.Vector3(0.08, 0.82, -0.04),
      new THREE.Vector3(0.09, 0.56, -0.03),
      new THREE.Vector3(0.09, 0.30, -0.02),
      new THREE.Vector3(0.09, 0.07, 0.03),
    ]),
    // Lumbar spine -> Right Leg / Foot
    new THREE.CatmullRomCurve3([
      new THREE.Vector3(0, 0.94, -0.045),
      new THREE.Vector3(-0.08, 0.82, -0.04),
      new THREE.Vector3(-0.09, 0.56, -0.03),
      new THREE.Vector3(-0.09, 0.30, -0.02),
      new THREE.Vector3(-0.09, 0.07, 0.03),
    ]),
  ];
}

export const Anatomy3DViewer = forwardRef<Anatomy3DViewerHandle, Anatomy3DViewerProps>(
  (props, ref) => {
    const mountRef = useRef<HTMLDivElement | null>(null);
    const propsRef = useRef(props);
    propsRef.current = props;

    const [loadingPct, setLoadingPct] = useState(0);
    const [loadingDone, setLoadingDone] = useState(false);
    const [webglError, setWebglError] = useState<string | null>(null);

    const apiRef = useRef<{
      applyVisuals: () => void;
      zoomBy: (factor: number) => void;
      setView: (view: 'front' | 'back' | 'left' | 'right' | 'reset') => void;
      focusMeshKeys: (keys: string[]) => void;
      focusRegion: (regionId: BodyRegionId) => void;
      focusCustom: (target: [number, number, number], distance: number) => void;
      replay4D: () => void;
    } | null>(null);

    useImperativeHandle(ref, () => ({
      zoomBy: (factor) => apiRef.current?.zoomBy(factor),
      setView: (view) => apiRef.current?.setView(view),
      focusMeshKeys: (keys) => apiRef.current?.focusMeshKeys(keys),
      focusRegion: (regionId) => apiRef.current?.focusRegion(regionId),
      focusCustom: (target, distance) => apiRef.current?.focusCustom(target, distance),
      replay4D: () => apiRef.current?.replay4D(),
    }));

    useEffect(() => {
      apiRef.current?.applyVisuals();
    }, [
      props.visualStyle,
      props.activeLayers,
      props.skinOpacity,
      props.muscleOpacity,
      props.isolateSelected,
      props.selectedMeshKeys,
      props.symptomHighlightKeys,
      props.darkTheme,
      props.autoRotate,
      props.fourDMode,
      props.activeAnimation,
      props.animPlaying,
      props.reducedMotion,
    ]);

    useEffect(() => {
      const container = mountRef.current;
      if (!container) return;

      let disposed = false;
      setLoadingDone(false);
      setLoadingPct(5);
      setWebglError(null);

      const isSoftwareGl = detectSoftwareGl();

      let renderer: THREE.WebGLRenderer;
      try {
        renderer = new THREE.WebGLRenderer({
          antialias: !isSoftwareGl,
          powerPreference: 'high-performance',
          alpha: false,
        });
      } catch (err) {
        const msg = err instanceof Error ? err.message : 'WebGL unavailable on this device';
        setWebglError(msg);
        propsRef.current.onLoadError?.(msg);
        return;
      }

      renderer.outputColorSpace = THREE.SRGBColorSpace;
      renderer.toneMapping = THREE.ACESFilmicToneMapping;
      renderer.toneMappingExposure = 1.18;
      renderer.localClippingEnabled = true;
      renderer.setPixelRatio(isSoftwareGl ? 1 : Math.min(window.devicePixelRatio || 1, 2));
      renderer.shadowMap.enabled = !isSoftwareGl;
      renderer.shadowMap.type = THREE.PCFSoftShadowMap;
      const initW = Math.max(container.clientWidth || 360, 1);
      const initH = Math.max(container.clientHeight || 480, 1);
      renderer.setSize(initW, initH);
      renderer.domElement.style.display = 'block';
      renderer.domElement.style.width = '100%';
      renderer.domElement.style.height = '100%';
      renderer.domElement.style.touchAction = 'none';
      container.innerHTML = '';
      container.appendChild(renderer.domElement);

      const procTextures = createAnatomyTextures(
        isSoftwareGl ? 1 : renderer.capabilities.getMaxAnisotropy()
      );

      // Clipping plane used strictly for the "Cutaway" skin split mode
      const skinClipPlane = new THREE.Plane(new THREE.Vector3(-1, 0, 0), 0.01);

      const scene = new THREE.Scene();
      const getBgHex = () => {
        if (propsRef.current.visualStyle === 'xray') return 0x050e1c;
        return propsRef.current.darkTheme ? 0x0d1726 : 0xf2f6fb;
      };
      const bgHex = getBgHex();
      scene.background = new THREE.Color(bgHex);
      scene.fog = new THREE.Fog(bgHex, 6.2, 13.0);

      // Studio environment reflections for realistic wet organs/bones/vessels
      const pmrem = new THREE.PMREMGenerator(renderer);
      const envTex = pmrem.fromScene(new RoomEnvironment(), 0.04).texture;
      scene.environment = envTex;
      pmrem.dispose();

      // 3-point warm/cool clinical studio lighting rig
      const hemi = new THREE.HemisphereLight(0xf6f9ff, 0x4b5563, 1.15);
      scene.add(hemi);

      const keyLight = new THREE.DirectionalLight(0xfff5e8, 1.85);
      keyLight.position.set(2.2, 3.8, 3.0);
      if (!isSoftwareGl) {
        keyLight.castShadow = true;
        keyLight.shadow.mapSize.set(1024, 1024);
        keyLight.shadow.camera.near = 0.5;
        keyLight.shadow.camera.far = 9;
        keyLight.shadow.camera.left = -1.1;
        keyLight.shadow.camera.right = 1.1;
        keyLight.shadow.camera.top = 2.1;
        keyLight.shadow.camera.bottom = -0.25;
        keyLight.shadow.bias = -0.0004;
        keyLight.shadow.normalBias = 0.015;
      }
      scene.add(keyLight);

      const fillLight = new THREE.DirectionalLight(0xc2dcff, 0.85);
      fillLight.position.set(-2.6, 1.9, 1.6);
      scene.add(fillLight);

      const rimLight = new THREE.DirectionalLight(0x93d1ff, 0.95);
      rimLight.position.set(0, 2.4, -2.8);
      scene.add(rimLight);

      // Subtle grounded pedestal disc
      const pedestalGeo = new THREE.CircleGeometry(0.58, 48);
      const pedestalMat = new THREE.MeshStandardMaterial({
        color: 0xdbe6f3,
        roughness: 0.92,
        metalness: 0.02,
        transparent: true,
        opacity: 0.5,
      });
      const pedestal = new THREE.Mesh(pedestalGeo, pedestalMat);
      pedestal.rotation.x = -Math.PI / 2;
      pedestal.position.y = -0.004;
      pedestal.receiveShadow = true;
      scene.add(pedestal);

      const ringGeo = new THREE.RingGeometry(0.42, 0.436, 64);
      const ringMat = new THREE.MeshBasicMaterial({
        color: 0x2563eb,
        transparent: true,
        opacity: 0.25,
        side: THREE.DoubleSide,
      });
      const ring = new THREE.Mesh(ringGeo, ringMat);
      ring.rotation.x = -Math.PI / 2;
      ring.position.y = -0.001;
      scene.add(ring);

      const camera = new THREE.PerspectiveCamera(38, initW / initH, 0.04, 25);
      const initDist = computeFullBodyDist(38, initW / initH);
      camera.position.set(0, 0.94, initDist);

      const controls = new OrbitControls(camera, renderer.domElement);
      controls.target.set(0, BODY_CENTER_Y, 0);
      controls.enableDamping = !isSoftwareGl;
      controls.dampingFactor = 0.08;
      controls.enablePan = true;
      controls.minDistance = 0.18;
      controls.maxDistance = 5.2;
      controls.maxPolarAngle = Math.PI * 0.94;
      controls.minPolarAngle = 0.06;
      controls.autoRotateSpeed = 1.4;
      controls.update();

      const camGoal: CameraGoal = {
        pos: camera.position.clone(),
        target: controls.target.clone(),
        active: false,
      };
      const cancelGoal = () => {
        camGoal.active = false;
      };
      controls.addEventListener('start', cancelGoal);

      const modelGroup = new THREE.Group();
      scene.add(modelGroup);

      const jointsGroup = new THREE.Group();
      scene.add(jointsGroup);

      const fxGroup = new THREE.Group();
      scene.add(fxGroup);

      const meshByKey = new Map<string, THREE.Mesh>();
      const allMeshes: THREE.Mesh[] = [];
      const baseMats = new Map<THREE.Mesh, BaseMatRecord>();
      const jointMeshes: THREE.Mesh[] = [];

      // Joint hotspots placed at real catalog anchors
      const jointGeo = new THREE.SphereGeometry(0.02, 16, 16);
      const jointRingGeo = new THREE.TorusGeometry(0.036, 0.0038, 10, 32);
      const jointArcMeshes: THREE.Mesh[] = [];

      ANATOMY_STRUCTURES.filter((s) => s.system === 'joints').forEach((s) => {
        const anchor = propsRef.current.sex === 'female' ? s.anchorFemale : s.anchor;
        if (!anchor) return;
        const mat = new THREE.MeshStandardMaterial({
          color: 0xff9a3c,
          emissive: 0xff7b1c,
          emissiveIntensity: 0.4,
          roughness: 0.35,
          metalness: 0.1,
          transparent: true,
          opacity: 0.78,
        });
        const jm = new THREE.Mesh(jointGeo, mat);
        jm.position.set(anchor[0], anchor[1], anchor[2]);
        jm.name = s.key;
        jm.userData.anatomyKey = s.key;
        jointsGroup.add(jm);
        jointMeshes.push(jm);

        const arcMat = new THREE.MeshBasicMaterial({
          color: 0xff9a3c,
          transparent: true,
          opacity: 0.85,
        });
        const arc = new THREE.Mesh(jointRingGeo, arcMat);
        arc.position.set(anchor[0], anchor[1], anchor[2]);
        arc.visible = false;
        fxGroup.add(arc);
        jointArcMeshes.push(arc);
      });

      // 4D Blood Circulation InstancedMesh particles
      const { arteries, veins } = buildCirculationCurves();
      const artCount = 72;
      const veinCount = 44;
      const cellGeo = new THREE.SphereGeometry(0.009, 8, 8);
      const artCellMat = new THREE.MeshBasicMaterial({ color: 0xff2233 });
      const veinCellMat = new THREE.MeshBasicMaterial({ color: 0x2575ff });
      const artCells = new THREE.InstancedMesh(cellGeo, artCellMat, artCount);
      const veinCells = new THREE.InstancedMesh(cellGeo, veinCellMat, veinCount);
      artCells.frustumCulled = false;
      veinCells.frustumCulled = false;
      artCells.visible = false;
      veinCells.visible = false;
      fxGroup.add(artCells);
      fxGroup.add(veinCells);

      // 4D Neural Signalling curves + glowing golden pulse spheres
      const neuralCurves = buildNeuralCurves();
      const neuralLinesGroup = new THREE.Group();
      neuralLinesGroup.visible = false;
      const neuralLineMat = new THREE.LineBasicMaterial({
        color: 0xfacc15,
        transparent: true,
        opacity: 0.45,
      });
      neuralCurves.forEach((curve) => {
        const pts = curve.getPoints(28);
        const geo = new THREE.BufferGeometry().setFromPoints(pts);
        neuralLinesGroup.add(new THREE.Line(geo, neuralLineMat));
      });
      fxGroup.add(neuralLinesGroup);

      const pulseCount = 42;
      const pulseGeo = new THREE.SphereGeometry(0.011, 10, 10);
      const pulseMat = new THREE.MeshBasicMaterial({ color: 0xffe45e });
      const neuralPulses = new THREE.InstancedMesh(pulseGeo, pulseMat, pulseCount);
      neuralPulses.frustumCulled = false;
      neuralPulses.visible = false;
      fxGroup.add(neuralPulses);

      // 4D Eye Blinking eyelid domes
      const lidGeo = new THREE.SphereGeometry(0.0165, 16, 12, 0, Math.PI * 2, 0, Math.PI * 0.56);
      const lidMat = new THREE.MeshStandardMaterial({
        color: 0xdca88a,
        roughness: 0.65,
        metalness: 0,
        transparent: true,
        opacity: 0.96,
      });
      const lidL = new THREE.Mesh(lidGeo, lidMat);
      const lidR = new THREE.Mesh(lidGeo, lidMat);
      lidL.visible = false;
      lidR.visible = false;
      fxGroup.add(lidL);
      fxGroup.add(lidR);

      // 4D Digestive Peristalsis ring
      const waveGeo = new THREE.TorusGeometry(0.036, 0.008, 10, 28);
      const waveMat = new THREE.MeshBasicMaterial({
        color: 0xf59e0b,
        transparent: true,
        opacity: 0.9,
      });
      const waveRing = new THREE.Mesh(waveGeo, waveMat);
      waveRing.visible = false;
      fxGroup.add(waveRing);

      let digestCurve: THREE.CatmullRomCurve3 | null = null;
      let animTime = 0;

      const updateSceneTheme = () => {
        const isXray = propsRef.current.visualStyle === 'xray';
        const dark = propsRef.current.darkTheme || isXray;
        const c = isXray ? 0x050e1c : dark ? 0x0d1726 : 0xf2f6fb;
        (scene.background as THREE.Color).setHex(c);
        if (scene.fog instanceof THREE.Fog) scene.fog.color.setHex(c);
        pedestalMat.color.setHex(isXray ? 0x0b2545 : dark ? 0x1a2c47 : 0xdbe6f3);
        ringMat.color.setHex(isXray ? 0x38bdf8 : dark ? 0x3b82f6 : 0x2563eb);
        ringMat.opacity = isXray ? 0.5 : 0.25;
      };

      const applyVisuals = () => {
        updateSceneTheme();
        const {
          visualStyle,
          activeLayers,
          skinOpacity,
          muscleOpacity,
          isolateSelected,
          selectedMeshKeys,
          symptomHighlightKeys,
          autoRotate,
          reducedMotion,
          fourDMode,
          activeAnimation,
        } = propsRef.current;

        const layerSet = new Set(activeLayers);
        const selSet = new Set(selectedMeshKeys);
        const symSet = new Set(symptomHighlightKeys);
        const hasSelection = selSet.size > 0;

        controls.autoRotate = Boolean(autoRotate && !reducedMotion && !fourDMode && !isSoftwareGl);

        allMeshes.forEach((mesh) => {
          const key = String(mesh.userData.anatomyKey || mesh.name);
          const layer = MESH_KEY_TO_LAYER[key] || 'digestive';
          const rec = baseMats.get(mesh);
          if (!rec) return;

          const isSelected = selSet.has(key);
          const isSymptom = symSet.has(key);
          const layerOn = layerSet.has(layer);

          // Ensure target structures stay visible in 4D mode
          let forceShow = false;
          if (fourDMode) {
            if (activeAnimation === 'heartbeat' && ['heart', 'aorta', 'coronary_arteries'].includes(key)) forceShow = true;
            if (activeAnimation === 'breathing' && ['lung_l', 'lung_r', 'diaphragm', 'ribs_l', 'ribs_r', 'trachea', 'bronchi'].includes(key)) forceShow = true;
            if (activeAnimation === 'circulation' && ['heart', 'aorta', 'vena_cava_inferior', 'vena_cava_superior', 'arteries_leg_l', 'arteries_leg_r', 'veins_leg_l', 'veins_leg_r'].includes(key)) forceShow = true;
            if (activeAnimation === 'neural' && ['brain', 'cerebellum', 'brainstem', 'spinal_cord', 'cranial_nerves'].includes(key)) forceShow = true;
            if (activeAnimation === 'muscle' && ['upper_arm_muscles_l', 'upper_arm_muscles_r', 'quadriceps_l', 'quadriceps_r', 'chest_muscles_l', 'chest_muscles_r', 'calf_l', 'calf_r'].includes(key)) forceShow = true;
            if (activeAnimation === 'digestion' && ['esophagus', 'stomach', 'small_intestine', 'colon'].includes(key)) forceShow = true;
            if (activeAnimation === 'blinking' && ['eye_l', 'eye_r', 'skull'].includes(key)) forceShow = true;
          }

          // Track clipping change so Three.js recompiles skin shader reliably when entering/leaving Cutaway
          const hadClip = Boolean(rec.material.clippingPlanes && rec.material.clippingPlanes.length > 0);
          const wantClip = key === 'skin' && visualStyle === 'cutaway';
          rec.material.clippingPlanes = wantClip ? [skinClipPlane] : null;
          if (key === 'skin' && hadClip !== wantClip) {
            rec.material.needsUpdate = true;
          }

          // SKIN HANDLING (Natural warm / Translucent blue-tinted glass / Cutaway split / X-Ray contour)
          if (key === 'skin') {
            const visible = (layerOn || visualStyle === 'cutaway' || visualStyle === 'xray') && skinOpacity > 0.02 && !isolateSelected;
            mesh.visible = visible;
            if (!visible) return;
            mesh.renderOrder = 10;

            if (visualStyle === 'cutaway') {
              // Half-body natural skin cutaway showing real muscles & organs on the right half
              rec.material.color.setHex(0xe3ad8d);
              rec.material.roughness = 0.56;
              rec.material.transparent = skinOpacity < 0.96;
              rec.material.depthWrite = skinOpacity >= 0.96;
              rec.material.opacity = Math.max(0.15, skinOpacity);
              rec.material.emissive.setHex(0x000000);
              rec.material.emissiveIntensity = 0;
            } else if (visualStyle === 'natural') {
              rec.material.color.setHex(0xe3ad8d);
              rec.material.roughness = 0.56;
              rec.material.transparent = skinOpacity < 0.98;
              rec.material.depthWrite = skinOpacity >= 0.92;
              rec.material.opacity = skinOpacity;
              rec.material.emissive.setHex(0x000000);
              rec.material.emissiveIntensity = 0;
            } else if (visualStyle === 'xray') {
              rec.material.color.setHex(0x38bdf8);
              rec.material.roughness = 0.25;
              rec.material.transparent = true;
              rec.material.depthWrite = false;
              rec.material.opacity = Math.min(0.18, skinOpacity * 0.26);
              rec.material.emissive.setHex(0x0ea5e9);
              rec.material.emissiveIntensity = 0.28;
            } else {
              // Translucent clinical glass shell (clean warm-cyan tint, matches reference #2/#3/#4!)
              rec.material.color.setHex(0x7cc4fa);
              rec.material.roughness = 0.22;
              rec.material.transparent = true;
              rec.material.depthWrite = false;
              rec.material.opacity = Math.min(0.32, skinOpacity * (fourDMode ? 0.16 : 0.34));
              rec.material.emissive.setHex(0x1d4ed8);
              rec.material.emissiveIntensity = 0.08;
            }
            return;
          }

          // ISOLATE MODE
          if (isolateSelected && hasSelection) {
            mesh.visible = true;
            rec.material.color.copy(rec.baseColor);
            if (isSelected) {
              rec.material.transparent = rec.baseTransparent;
              rec.material.opacity = 1;
              rec.material.depthWrite = true;
              rec.material.emissive.setHex(0x00c8a8);
              rec.material.emissiveIntensity = 0.28;
            } else {
              rec.material.transparent = true;
              rec.material.opacity = layer === 'skeletal' ? 0.13 : 0.04;
              rec.material.depthWrite = false;
              rec.material.emissive.setHex(0x000000);
              rec.material.emissiveIntensity = 0;
            }
            return;
          }

          mesh.visible = layerOn || forceShow || isSelected || (visualStyle === 'cutaway' && (layer === 'muscular' || layer === 'skeletal'));
          if (!mesh.visible) return;

          // X-RAY DIAGNOSTIC STYLING
          if (visualStyle === 'xray') {
            if (layer === 'skeletal') {
              rec.material.color.setHex(0xdcf3ff);
              rec.material.emissive.setHex(0x38bdf8);
              rec.material.emissiveIntensity = isSelected ? 0.65 : 0.22;
              rec.material.transparent = true;
              rec.material.opacity = 0.92;
              rec.material.depthWrite = true;
            } else {
              rec.material.color.copy(rec.baseColor);
              rec.material.emissive.setHex(isSelected ? 0x00e5be : isSymptom ? 0xf59e0b : 0x0284c7);
              rec.material.emissiveIntensity = isSelected ? 0.45 : isSymptom ? 0.32 : 0.12;
              rec.material.transparent = true;
              rec.material.opacity = isSelected ? 0.95 : layer === 'muscular' ? 0.22 : 0.52;
              rec.material.depthWrite = isSelected;
            }
            return;
          }

          // NORMAL / TRANSLUCENT / CUTAWAY NATURAL COLORED PBR RENDERING
          rec.material.color.copy(rec.baseColor);
          rec.material.roughness = rec.baseRoughness;

          if (layer === 'muscular' && !isSelected) {
            const mo = visualStyle === 'cutaway' ? Math.max(0.88, muscleOpacity) : Math.max(0.1, muscleOpacity);
            rec.material.transparent = mo < 0.97;
            rec.material.depthWrite = mo >= 0.85;
            rec.material.opacity = mo;
          } else {
            rec.material.transparent = rec.baseTransparent;
            rec.material.depthWrite = rec.baseDepthWrite;
            rec.material.opacity = rec.baseOpacity;
          }

          if (isSelected) {
            rec.material.emissive.setHex(0x00c8a8);
            rec.material.emissiveIntensity = 0.34;
          } else if (isSymptom) {
            rec.material.emissive.setHex(0xf59e0b);
            rec.material.emissiveIntensity = 0.32;
          } else if (fourDMode && activeAnimation === 'neural' && layer === 'nervous') {
            rec.material.emissive.setHex(0xfacc15);
            rec.material.emissiveIntensity = 0.32;
          } else {
            rec.material.emissive.setHex(0x000000);
            rec.material.emissiveIntensity = 0;
          }

          if (!fourDMode) {
            mesh.scale.copy(rec.baseScale);
            mesh.position.copy(rec.basePos);
          }
        });

        // Joint markers
        const showJoints = layerSet.has('skeletal') || (fourDMode && activeAnimation === 'joints');
        jointsGroup.visible = showJoints && !isolateSelected;
        jointMeshes.forEach((jm) => {
          const sel = selSet.has(jm.name);
          const sym = symSet.has(jm.name);
          const mat = jm.material as THREE.MeshStandardMaterial;
          mat.color.setHex(sel ? 0x00d1a8 : sym ? 0xef4444 : 0xff9a3c);
          mat.emissive.setHex(sel ? 0x00a888 : sym ? 0xc81e1e : 0xff7b1c);
          mat.emissiveIntensity = sel ? 0.78 : sym ? 0.65 : 0.36;
          jm.scale.setScalar(sel ? 1.4 : fourDMode && activeAnimation === 'joints' ? 1.25 : 0.8);
        });

        // Toggle 4D FX objects
        artCells.visible = fourDMode && activeAnimation === 'circulation';
        veinCells.visible = fourDMode && activeAnimation === 'circulation';
        neuralLinesGroup.visible = fourDMode && activeAnimation === 'neural';
        neuralPulses.visible = fourDMode && activeAnimation === 'neural';
        jointArcMeshes.forEach((arc) => {
          arc.visible = fourDMode && activeAnimation === 'joints';
        });
        waveRing.visible = fourDMode && activeAnimation === 'digestion' && Boolean(digestCurve);
        lidL.visible = fourDMode && activeAnimation === 'blinking' && meshByKey.has('eye_l');
        lidR.visible = fourDMode && activeAnimation === 'blinking' && meshByKey.has('eye_r');
      };

      const setCameraGoal = (pos: THREE.Vector3, target: THREE.Vector3) => {
        camGoal.pos.copy(pos);
        camGoal.target.copy(target);
        camGoal.active = true;
      };

      const setView = (view: 'front' | 'back' | 'left' | 'right' | 'reset') => {
        const d = computeFullBodyDist(camera.fov, camera.aspect);
        const t = new THREE.Vector3(0, BODY_CENTER_Y, 0);
        if (view === 'reset' || view === 'front') setCameraGoal(new THREE.Vector3(0, 0.94, d), t);
        else if (view === 'back') setCameraGoal(new THREE.Vector3(0, 0.94, -d), t);
        else if (view === 'left') setCameraGoal(new THREE.Vector3(d, 0.94, 0), t);
        else if (view === 'right') setCameraGoal(new THREE.Vector3(-d, 0.94, 0), t);
      };

      const zoomBy = (factor: number) => {
        const offset = _v1.copy(camera.position).sub(controls.target);
        const nextLen = THREE.MathUtils.clamp(offset.length() * factor, controls.minDistance, controls.maxDistance);
        offset.setLength(nextLen);
        setCameraGoal(controls.target.clone().add(offset), controls.target.clone());
      };

      const focusMeshKeys = (keys: string[]) => {
        _box.makeEmpty();
        let found = false;
        keys.forEach((k) => {
          const m = meshByKey.get(k);
          if (m) {
            _box.expandByObject(m);
            found = true;
          } else {
            const jm = jointMeshes.find((j) => j.name === k);
            if (jm) {
              _box.expandByPoint(jm.position);
              found = true;
            }
          }
        });
        if (!found || _box.isEmpty()) return;
        _box.getBoundingSphere(_sphere);
        const radius = Math.max(_sphere.radius, 0.065);
        const dir = _v1.copy(camera.position).sub(controls.target);
        if (dir.lengthSq() < 0.0001) dir.set(0, 0.05, 1);
        dir.normalize();
        const dist = THREE.MathUtils.clamp(radius * 3.1, 0.30, 2.3);
        const target = _sphere.center.clone();
        setCameraGoal(target.clone().addScaledVector(dir, dist), target);
      };

      const focusRegion = (regionId: BodyRegionId) => {
        const reg = REGION_DEFINITIONS.find((r) => r.id === regionId);
        if (!reg) return;
        const target = new THREE.Vector3(...reg.target);
        const zDir = reg.defaultAngle === 'back' ? -1 : 1;
        setCameraGoal(new THREE.Vector3(reg.target[0], reg.target[1] + 0.04, zDir * reg.distance), target);
      };

      const focusCustom = (targetArr: [number, number, number], distance: number) => {
        const target = new THREE.Vector3(...targetArr);
        setCameraGoal(new THREE.Vector3(target.x + 0.14, target.y + 0.12, target.z + distance), target);
      };

      apiRef.current = {
        applyVisuals,
        zoomBy,
        setView,
        focusMeshKeys,
        focusRegion,
        focusCustom,
        replay4D: () => {
          animTime = 0;
        },
      };

      // Load real CC BY 4.0 GLB model
      const gltfUrl =
        propsRef.current.sex === 'male' ? '/models/anatomy-male.glb' : '/models/anatomy-female.glb';

      const loader = new GLTFLoader();
      loader.setMeshoptDecoder(MeshoptDecoder);
      loader.load(
        gltfUrl,
        (gltf) => {
          if (disposed) return;
          const root = gltf.scene;
          root.traverse((obj) => {
            if (!(obj instanceof THREE.Mesh)) return;
            const key = obj.name || obj.parent?.name || '';
            if (!key) return;
            obj.userData.anatomyKey = key;
            obj.castShadow = !isSoftwareGl && key !== 'skin';
            obj.receiveShadow = !isSoftwareGl;

            // APPLY REAL ANATOMICAL COLORS from open-anatomy-3d catalog (GLB ships with 0 materials!)
            const catalogEntry = ANATOMY_BY_KEY[key];
            const layer = MESH_KEY_TO_LAYER[key] || 'digestive';
            const hex = catalogEntry?.color || '#d8a898';

            let roughness = 0.48;
            let metalness = 0.02;
            let clearcoat = 0.0;
            let map: THREE.Texture | null = null;
            let bumpMap: THREE.Texture | null = null;
            let bumpScale = 0.0;

            if (layer === 'muscular') {
              generateBoxProjectionUVs(obj.geometry, 7.5);
              map = procTextures.muscleMap;
              bumpMap = procTextures.muscleBump;
              bumpScale = 0.0055;
              roughness = 0.52;
              clearcoat = 0.14;
            } else if (layer === 'skeletal') {
              generateBoxProjectionUVs(obj.geometry, 6.0);
              bumpMap = procTextures.boneBump;
              bumpScale = 0.0022;
              roughness = 0.58;
              metalness = 0.01;
            } else if (layer === 'circulatory') {
              roughness = 0.28;
              clearcoat = 0.48;
              metalness = 0.04;
            } else if (key === 'brain' || key === 'cerebellum') {
              generateBoxProjectionUVs(obj.geometry, 10.5);
              bumpMap = procTextures.brainBump;
              bumpScale = 0.005;
              roughness = 0.40;
              clearcoat = 0.28;
            } else if (key === 'lung_l' || key === 'lung_r') {
              generateBoxProjectionUVs(obj.geometry, 8.0);
              bumpMap = procTextures.lungBump;
              bumpScale = 0.0035;
              roughness = 0.46;
              clearcoat = 0.2;
            } else if (key === 'eye_l' || key === 'eye_r') {
              roughness = 0.08;
              clearcoat = 0.95;
            } else if (key === 'skin') {
              roughness = 0.54;
              clearcoat = 0.08;
            } else if (layer === 'nervous') {
              roughness = 0.34;
              clearcoat = 0.22;
            } else {
              // Organs (liver, stomach, intestines, kidneys, bladder, etc.)
              roughness = 0.34;
              clearcoat = 0.36;
            }

            const mat = new THREE.MeshPhysicalMaterial({
              color: new THREE.Color(hex),
              map,
              bumpMap,
              bumpScale,
              roughness,
              metalness,
              clearcoat,
              clearcoatRoughness: 0.32,
              side: key === 'skin' ? THREE.DoubleSide : THREE.FrontSide,
            });

            obj.material = mat;
            meshByKey.set(key, obj);
            allMeshes.push(obj);
            baseMats.set(obj, {
              material: mat,
              baseColor: new THREE.Color(hex),
              baseOpacity: 1,
              baseTransparent: false,
              baseDepthWrite: true,
              baseRoughness: roughness,
              baseScale: obj.scale.clone(),
              basePos: obj.position.clone(),
            });
          });

          modelGroup.add(root);

          // Align eyelids to real eyes
          const eyeL = meshByKey.get('eye_l');
          const eyeR = meshByKey.get('eye_r');
          if (eyeL) {
            new THREE.Box3().setFromObject(eyeL).getCenter(lidL.position);
            lidL.position.z += 0.002;
          }
          if (eyeR) {
            new THREE.Box3().setFromObject(eyeR).getCenter(lidR.position);
            lidR.position.z += 0.002;
          }

          // Compute real digestive peristalsis path
          const dPts: THREE.Vector3[] = [];
          ['esophagus', 'stomach', 'small_intestine', 'colon'].forEach((dk) => {
            const m = meshByKey.get(dk);
            if (m) {
              const c = new THREE.Vector3();
              new THREE.Box3().setFromObject(m).getCenter(c);
              dPts.push(c);
            }
          });
          if (dPts.length >= 2) {
            digestCurve = new THREE.CatmullRomCurve3(dPts);
          }

          // Frame full body cleanly head-to-toe for current aspect ratio
          const fullBox = new THREE.Box3().setFromObject(root);
          const center = new THREE.Vector3();
          fullBox.getCenter(center);
          const fitDist = computeFullBodyDist(camera.fov, camera.aspect);
          controls.target.set(0, Math.max(0.76, center.y), 0);
          camera.position.set(0, center.y + 0.05, fitDist);
          controls.update();

          applyVisuals();
          setLoadingPct(100);
          setLoadingDone(true);

          if (!isSoftwareGl) {
            renderer.compile(scene, camera);
          }
        },
        (progress) => {
          if (disposed || !progress.total) return;
          setLoadingPct(Math.min(96, Math.round((progress.loaded / progress.total) * 100)));
        },
        (err) => {
          if (disposed) return;
          const msg = err instanceof Error ? err.message : 'Unable to load 3D anatomy GLB model';
          setWebglError(msg);
          propsRef.current.onLoadError?.(msg);
        }
      );

      // Raycasting tap-to-select & double-tap to focus
      const raycaster = new THREE.Raycaster();
      const pointer = new THREE.Vector2();
      let downPos = { x: 0, y: 0, time: 0 };
      let lastTap = { key: '', time: 0 };

      const pickAtClient = (clientX: number, clientY: number): string | null => {
        const rect = renderer.domElement.getBoundingClientRect();
        pointer.x = ((clientX - rect.left) / rect.width) * 2 - 1;
        pointer.y = -((clientY - rect.top) / rect.height) * 2 + 1;
        raycaster.setFromCamera(pointer, camera);

        const candidates: THREE.Object3D[] = [];
        if (jointsGroup.visible) candidates.push(...jointMeshes);
        allMeshes.forEach((m) => {
          if (!m.visible) return;
          const k = String(m.userData.anatomyKey || m.name);
          if (k === 'skin' && (propsRef.current.visualStyle === 'translucent' || propsRef.current.visualStyle === 'xray' || propsRef.current.skinOpacity < 0.9)) {
            return;
          }
          candidates.push(m);
        });

        const hits = raycaster.intersectObjects(candidates, false);
        if (hits.length === 0) return null;
        return String(hits[0].object.userData.anatomyKey || hits[0].object.name || '');
      };

      const onPointerDown = (e: PointerEvent) => {
        downPos = { x: e.clientX, y: e.clientY, time: performance.now() };
      };
      const onPointerUp = (e: PointerEvent) => {
        const dx = e.clientX - downPos.x;
        const dy = e.clientY - downPos.y;
        const dt = performance.now() - downPos.time;
        if (dx * dx + dy * dy > 36 || dt > 420) return;
        const hitKey = pickAtClient(e.clientX, e.clientY);
        if (!hitKey) return;
        const now = performance.now();
        propsRef.current.onSelectMeshKey(hitKey);
        if (lastTap.key === hitKey && now - lastTap.time < 380) {
          focusMeshKeys([hitKey]);
          lastTap = { key: '', time: 0 };
        } else {
          lastTap = { key: hitKey, time: now };
        }
      };

      renderer.domElement.addEventListener('pointerdown', onPointerDown);
      renderer.domElement.addEventListener('pointerup', onPointerUp);

      const resizeObserver = new ResizeObserver(() => {
        if (disposed || !container) return;
        const w = Math.max(container.clientWidth, 1);
        const h = Math.max(container.clientHeight, 1);
        camera.aspect = w / h;
        camera.updateProjectionMatrix();
        renderer.setSize(w, h);
      });
      resizeObserver.observe(container);

      const scaleMeshCentered = (key: string, sx: number, sy: number, sz: number, dy = 0) => {
        const m = meshByKey.get(key);
        const rec = m ? baseMats.get(m) : null;
        if (!m || !rec) return;
        m.scale.set(rec.baseScale.x * sx, rec.baseScale.y * sy, rec.baseScale.z * sz);
        m.position.set(rec.basePos.x, rec.basePos.y + dy, rec.basePos.z);
      };

      const clock = new THREE.Clock();
      let frameId = 0;

      const animateStep = (delta: number) => {
        const p = propsRef.current;

        if (camGoal.active) {
          const damp = 1 - Math.exp(-7.5 * delta);
          camera.position.lerp(camGoal.pos, damp);
          controls.target.lerp(camGoal.target, damp);
          if (
            camera.position.distanceToSquared(camGoal.pos) < 0.0001 &&
            controls.target.distanceToSquared(camGoal.target) < 0.0001
          ) {
            camera.position.copy(camGoal.pos);
            controls.target.copy(camGoal.target);
            camGoal.active = false;
          }
        }

        if (p.fourDMode && p.animPlaying && !p.reducedMotion) {
          animTime += delta * p.animSpeed;
        }

        if (p.fourDMode) {
          const t = animTime;
          if (p.activeAnimation === 'heartbeat') {
            const phase = (t * 1.2) % 1;
            const lub = Math.exp(-Math.pow((phase - 0.14) / 0.065, 2));
            const dub = 0.65 * Math.exp(-Math.pow((phase - 0.34) / 0.055, 2));
            const beat = 1 + 0.08 * (lub + dub);
            scaleMeshCentered('heart', beat, beat, beat);
            const aortaBeat = 1 + 0.032 * Math.exp(-Math.pow((phase - 0.22) / 0.09, 2));
            scaleMeshCentered('aorta', aortaBeat, 1, aortaBeat);
          } else if (p.activeAnimation === 'breathing') {
            const br = 0.5 - 0.5 * Math.cos(t * 1.55);
            scaleMeshCentered('lung_l', 1 + 0.07 * br, 1 + 0.05 * br, 1 + 0.08 * br);
            scaleMeshCentered('lung_r', 1 + 0.07 * br, 1 + 0.05 * br, 1 + 0.08 * br);
            scaleMeshCentered('diaphragm', 1 + 0.025 * br, 1 - 0.04 * br, 1, -0.02 * br);
            scaleMeshCentered('ribs_l', 1 + 0.03 * br, 1, 1 + 0.04 * br, 0.008 * br);
            scaleMeshCentered('ribs_r', 1 + 0.03 * br, 1, 1 + 0.04 * br, 0.008 * br);
          } else if (p.activeAnimation === 'circulation') {
            for (let i = 0; i < artCount; i++) {
              const curve = arteries[i % arteries.length];
              const u = (t * 0.28 + i / artCount) % 1;
              curve.getPointAt(u, _v2);
              _dummy.position.copy(_v2);
              _dummy.scale.setScalar(0.85 + 0.25 * Math.sin(u * Math.PI));
              _dummy.updateMatrix();
              artCells.setMatrixAt(i, _dummy.matrix);
            }
            artCells.instanceMatrix.needsUpdate = true;

            for (let i = 0; i < veinCount; i++) {
              const curve = veins[i % veins.length];
              const u = (t * 0.21 + i / veinCount) % 1;
              curve.getPointAt(u, _v2);
              _dummy.position.copy(_v2);
              _dummy.scale.setScalar(0.8 + 0.2 * Math.sin(u * Math.PI));
              _dummy.updateMatrix();
              veinCells.setMatrixAt(i, _dummy.matrix);
            }
            veinCells.instanceMatrix.needsUpdate = true;

            const pulse = 1 + 0.05 * Math.abs(Math.sin(t * 3.6));
            scaleMeshCentered('heart', pulse, pulse, pulse);
          } else if (p.activeAnimation === 'neural') {
            for (let i = 0; i < pulseCount; i++) {
              const curve = neuralCurves[i % neuralCurves.length];
              const u = (t * 0.55 + i / pulseCount) % 1;
              curve.getPointAt(u, _v2);
              _dummy.position.copy(_v2);
              const flare = 0.75 + 0.55 * Math.sin(u * Math.PI);
              _dummy.scale.setScalar(flare);
              _dummy.updateMatrix();
              neuralPulses.setMatrixAt(i, _dummy.matrix);
            }
            neuralPulses.instanceMatrix.needsUpdate = true;
            const brainPulse = 1 + 0.015 * Math.sin(t * 5.2);
            scaleMeshCentered('brain', brainPulse, brainPulse, brainPulse);
          } else if (p.activeAnimation === 'muscle') {
            const c = 0.5 - 0.5 * Math.cos(t * 2.4);
            scaleMeshCentered('upper_arm_muscles_l', 1 + 0.09 * c, 1 - 0.02 * c, 1 + 0.09 * c);
            scaleMeshCentered('upper_arm_muscles_r', 1 + 0.09 * (1 - c), 1 - 0.02 * (1 - c), 1 + 0.09 * (1 - c));
            scaleMeshCentered('quadriceps_l', 1 + 0.065 * c, 1, 1 + 0.065 * c);
            scaleMeshCentered('quadriceps_r', 1 + 0.065 * (1 - c), 1, 1 + 0.065 * (1 - c));
            scaleMeshCentered('chest_muscles_l', 1 + 0.045 * c, 1, 1 + 0.045 * c);
            scaleMeshCentered('chest_muscles_r', 1 + 0.045 * c, 1, 1 + 0.045 * c);
          } else if (p.activeAnimation === 'joints') {
            jointArcMeshes.forEach((arc, idx) => {
              const s = 0.82 + 0.48 * (0.5 - 0.5 * Math.cos(t * 2.2 + idx * 0.7));
              arc.scale.setScalar(s);
              arc.rotation.y = t * 1.4 + idx;
              arc.rotation.x = Math.sin(t * 1.8 + idx) * 0.65;
            });
          } else if (p.activeAnimation === 'digestion' && digestCurve) {
            const u = (t * 0.24) % 1;
            digestCurve.getPointAt(u, _v2);
            digestCurve.getTangentAt(u, _v3);
            waveRing.position.copy(_v2);
            waveRing.lookAt(_v2.x + _v3.x, _v2.y + _v3.y, _v2.z + _v3.z);
            waveRing.scale.setScalar(0.7 + 0.5 * Math.sin(t * 5));
            const gutPulse = 1 + 0.03 * Math.sin(t * 3.0);
            scaleMeshCentered('stomach', gutPulse, 1, gutPulse);
            scaleMeshCentered('small_intestine', 1 + 0.025 * Math.cos(t * 3.5), 1, 1 + 0.025 * Math.cos(t * 3.5));
          } else if (p.activeAnimation === 'blinking') {
            const cycle = t % 3.2;
            const closed = cycle < 0.24 ? Math.sin((cycle / 0.24) * Math.PI) : 0;
            lidL.rotation.x = THREE.MathUtils.lerp(-Math.PI * 0.56, 0.22, closed);
            lidR.rotation.x = THREE.MathUtils.lerp(-Math.PI * 0.56, 0.22, closed);
            _color.setHex(closed > 0.5 ? 0xc08a6d : 0xdca88a);
            lidMat.color.copy(_color);
          }
        }

        controls.update();
      };

      const afterDraw = (cb: () => void) => {
        const gl = renderer.getContext() as WebGL2RenderingContext;
        if (!gl || typeof gl.fenceSync !== 'function') {
          frameId = window.setTimeout(cb, 80);
          return;
        }
        const sync = gl.fenceSync(gl.SYNC_GPU_COMMANDS_COMPLETE, 0);
        gl.flush();
        const poll = () => {
          if (disposed) {
            if (sync) gl.deleteSync(sync);
            return;
          }
          const status = sync ? gl.getSyncParameter(sync, gl.SYNC_STATUS) : gl.SIGNALED;
          if (status === gl.UNSIGNALED) frameId = window.setTimeout(poll, 8);
          else {
            if (sync) gl.deleteSync(sync);
            frameId = window.setTimeout(cb, 80);
          }
        };
        frameId = window.setTimeout(poll, 8);
      };

      const tick = () => {
        if (disposed) return;
        const delta = Math.min(clock.getDelta(), 0.05);
        animateStep(delta);
        renderer.render(scene, camera);
        if (isSoftwareGl) afterDraw(tick);
        else frameId = requestAnimationFrame(tick);
      };
      tick();

      return () => {
        disposed = true;
        cancelAnimationFrame(frameId);
        clearTimeout(frameId);
        resizeObserver.disconnect();
        renderer.domElement.removeEventListener('pointerdown', onPointerDown);
        renderer.domElement.removeEventListener('pointerup', onPointerUp);
        controls.removeEventListener('start', cancelGoal);
        controls.dispose();
        apiRef.current = null;

        scene.traverse((obj) => {
          if (obj instanceof THREE.Mesh || obj instanceof THREE.InstancedMesh || obj instanceof THREE.Line) {
            obj.geometry?.dispose();
            if (Array.isArray(obj.material)) obj.material.forEach((m) => m.dispose());
            else obj.material?.dispose();
          }
        });
        procTextures.dispose();
        envTex.dispose();
        renderer.dispose();
      };
    }, [props.sex]);

    return (
      <div className="relative h-full w-full overflow-hidden">
        <div ref={mountRef} className="h-full w-full" />

        {!loadingDone && !webglError && (
          <div className="absolute inset-0 flex flex-col items-center justify-center bg-[#F2F6FB] px-6 text-center dark:bg-[#0D1726]">
            <div className="h-11 w-11 animate-spin rounded-full border-4 border-[#2563EB]/20 border-t-[#2563EB]" />
            <p className="mt-3 text-xs font-bold text-[#1E3A5F] dark:text-[#DCEAFF]">
              Loading colored 3D anatomy ({props.sex === 'female' ? 'Female' : 'Male'})…
            </p>
            <div className="mt-2 h-1.5 w-44 overflow-hidden rounded-full bg-[#CBD8EA] dark:bg-[#1E3554]">
              <div
                className="h-full bg-[#2563EB] transition-all duration-200"
                style={{ width: `${loadingPct}%` }}
              />
            </div>
            <p className="mt-1.5 text-[10px] text-[#5B7290] dark:text-[#8FA8C8]">
              {loadingPct}% • BodyParts3D + HuBMAP GLB (CC BY 4.0)
            </p>
          </div>
        )}

        {webglError && (
          <div className="absolute inset-0 flex flex-col items-center justify-center bg-[#0B1726] p-5 text-center text-white">
            <img
              src="/images/body_front.jpg"
              alt="2D anatomy fallback"
              className="h-56 w-auto rounded-xl object-contain opacity-90"
            />
            <p className="mt-3 text-xs font-bold text-amber-300">
              WebGL 3D unavailable on this device
            </p>
            <p className="mt-1 max-w-[260px] text-[11px] text-slate-300">
              Showing simplified 2D anatomical reference fallback. Open the Atlas tab to browse the learning library.
            </p>
          </div>
        )}
      </div>
    );
  }
);

Anatomy3DViewer.displayName = 'Anatomy3DViewer';
