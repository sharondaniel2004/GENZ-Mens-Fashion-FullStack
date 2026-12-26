import * as THREE from 'three';

function createFabricTextures() {
  const size = 256;
  const colorCanvas = document.createElement('canvas');
  colorCanvas.width = size;
  colorCanvas.height = size;
  const ctx = colorCanvas.getContext('2d');

  ctx.fillStyle = '#18181b';
  ctx.fillRect(0, 0, size, size);

  const bumpCanvas = document.createElement('canvas');
  bumpCanvas.width = size;
  bumpCanvas.height = size;
  const bCtx = bumpCanvas.getContext('2d');
  bCtx.fillStyle = '#7f7f7f';
  bCtx.fillRect(0, 0, size, size);

  // Fine woven cotton twill texture
  for (let y = 0; y < size; y += 4) {
    for (let x = 0; x < size; x += 4) {
      const weave = ((x + y) / 4) % 2 === 0;
      ctx.fillStyle = weave ? 'rgba(255,255,255,0.035)' : 'rgba(0,0,0,0.08)';
      ctx.fillRect(x, y, 2, 2);
      bCtx.fillStyle = weave ? '#9a9a9a' : '#646464';
      bCtx.fillRect(x, y, 2, 2);
    }
  }

  const map = new THREE.CanvasTexture(colorCanvas);
  const bumpMap = new THREE.CanvasTexture(bumpCanvas);
  [map, bumpMap].forEach(t => {
    t.wrapS = THREE.RepeatWrapping;
    t.wrapT = THREE.RepeatWrapping;
    t.repeat.set(8, 8);
  });
  return { map, bumpMap };
}

function buildOversizedShirtGroup(fabricMat, trimMat) {
  const shirt = new THREE.Group();

  // Main boxy torso
  const torsoGeo = new THREE.BoxGeometry(2.15, 2.75, 0.56, 16, 20, 4);
  const pos = torsoGeo.attributes.position;
  for (let i = 0; i < pos.count; i++) {
    const x = pos.getX(i);
    const y = pos.getY(i);
    const z = pos.getZ(i);
    // Subtle natural drape curvature
    const drape = Math.sin(y * 1.4) * 0.04 + Math.cos(x * 1.8) * 0.04;
    pos.setZ(i, z + (z >= 0 ? drape : -drape * 0.6));
  }
  torsoGeo.computeVertexNormals();
  const torso = new THREE.Mesh(torsoGeo, fabricMat);
  torso.castShadow = true;
  torso.receiveShadow = true;
  shirt.add(torso);

  // Drop-shoulder oversized sleeves
  const sleeveGeo = new THREE.CylinderGeometry(0.36, 0.43, 1.8, 24);
  const leftSleeve = new THREE.Mesh(sleeveGeo, fabricMat);
  leftSleeve.position.set(-1.55, 0.55, 0);
  leftSleeve.rotation.z = Math.PI / 5.2;
  leftSleeve.castShadow = true;
  shirt.add(leftSleeve);

  const rightSleeve = new THREE.Mesh(sleeveGeo, fabricMat);
  rightSleeve.position.set(1.55, 0.55, 0);
  rightSleeve.rotation.z = -Math.PI / 5.2;
  rightSleeve.castShadow = true;
  shirt.add(rightSleeve);

  // Structured spread collar
  const collarGeo = new THREE.TorusGeometry(0.46, 0.085, 16, 40, Math.PI * 1.78);
  const collar = new THREE.Mesh(collarGeo, fabricMat);
  collar.rotation.x = Math.PI / 2.2;
  collar.rotation.z = Math.PI * 0.61;
  collar.position.set(0, 1.42, 0.02);
  collar.castShadow = true;
  shirt.add(collar);

  // Front placket & matte lime-accented buttons
  const placket = new THREE.Mesh(new THREE.BoxGeometry(0.22, 2.55, 0.04), fabricMat);
  placket.position.set(0, 0.03, 0.31);
  shirt.add(placket);

  const buttonGeo = new THREE.CylinderGeometry(0.035, 0.035, 0.03, 16);
  for (let i = 0; i < 6; i++) {
    const btn = new THREE.Mesh(buttonGeo, i === 0 ? trimMat : fabricMat);
    btn.rotation.x = Math.PI / 2;
    btn.position.set(0, 1.0 - i * 0.38, 0.34);
    shirt.add(btn);
  }

  // Minimal utility chest pocket
  const pocket = new THREE.Mesh(new THREE.BoxGeometry(0.56, 0.64, 0.04), fabricMat);
  pocket.position.set(0.56, 0.42, 0.31);
  shirt.add(pocket);

  // Electric lime cuff signature stitch accent
  const seam = new THREE.Mesh(new THREE.BoxGeometry(2.16, 0.02, 0.58), trimMat);
  seam.position.set(0, -1.36, 0);
  shirt.add(seam);

  return shirt;
}

export function initShirtScene(container) {
  if (!container) return null;

  const isMobile = window.innerWidth < 768;
  const scene = new THREE.Scene();

  const camera = new THREE.PerspectiveCamera(
    36,
    container.clientWidth / Math.max(container.clientHeight, 1),
    0.1,
    100
  );
  camera.position.set(isMobile ? 0 : -1.25, 0.35, isMobile ? 8.6 : 6.4);

  let renderer;
  try {
    renderer = new THREE.WebGLRenderer({ antialias: !isMobile, alpha: true, powerPreference: 'high-performance' });
  } catch {
    return null;
  }

  renderer.setSize(container.clientWidth, container.clientHeight);
  renderer.setPixelRatio(Math.min(window.devicePixelRatio, isMobile ? 1.5 : 2));
  renderer.shadowMap.enabled = !isMobile;
  renderer.shadowMap.type = THREE.PCFSoftShadowMap;
  renderer.toneMapping = THREE.ACESFilmicToneMapping;
  renderer.toneMappingExposure = 1.15;
  container.appendChild(renderer.domElement);

  // Studio Lighting
  const ambient = new THREE.AmbientLight(0xffffff, 0.45);
  scene.add(ambient);

  const keyLight = new THREE.DirectionalLight(0xf5f3ef, 2.2);
  keyLight.position.set(4, 6, 5);
  keyLight.castShadow = !isMobile;
  scene.add(keyLight);

  const rimLight = new THREE.DirectionalLight(0xc6ff00, 1.35);
  rimLight.position.set(-5, 2, -4);
  scene.add(rimLight);

  const fillLight = new THREE.DirectionalLight(0xa1a1a1, 0.75);
  fillLight.position.set(-3, -2, 4);
  scene.add(fillLight);

  const { map, bumpMap } = createFabricTextures();
  const fabricMat = new THREE.MeshStandardMaterial({
    color: 0x1e1e20,
    map,
    bumpMap,
    bumpScale: 0.025,
    roughness: 0.82,
    metalness: 0.05
  });

  const trimMat = new THREE.MeshStandardMaterial({
    color: 0xc6ff00,
    roughness: 0.35,
    metalness: 0.25,
    emissive: 0x263300,
    emissiveIntensity: 0.35
  });

  const shirt = buildOversizedShirtGroup(fabricMat, trimMat);
  shirt.position.set(isMobile ? 0 : 1.55, isMobile ? -0.45 : -0.1, 0);
  shirt.rotation.y = -0.42;
  scene.add(shirt);

  // Pointer parallax
  const pointer = { x: 0, y: 0 };
  const onPointerMove = (e) => {
    pointer.x = (e.clientX / window.innerWidth - 0.5) * 2;
    pointer.y = (e.clientY / window.innerHeight - 0.5) * 2;
  };
  window.addEventListener('pointermove', onPointerMove, { passive: true });

  const state = { scrollRotation: 0 };
  const clock = new THREE.Clock();
  let frameId = 0;

  function animate() {
    frameId = requestAnimationFrame(animate);
    const t = clock.getElapsedTime();
    shirt.position.y = (isMobile ? -0.45 : -0.1) + Math.sin(t * 1.1) * 0.09;
    shirt.rotation.y = -0.42 + state.scrollRotation + pointer.x * 0.16;
    shirt.rotation.x = pointer.y * 0.07;
    renderer.render(scene, camera);
  }
  animate();

  const onResize = () => {
    const w = container.clientWidth;
    const h = Math.max(container.clientHeight, 1);
    camera.aspect = w / h;
    camera.updateProjectionMatrix();
    renderer.setSize(w, h);
  };
  window.addEventListener('resize', onResize);

  return {
    shirt,
    camera,
    state,
    destroy() {
      cancelAnimationFrame(frameId);
      window.removeEventListener('pointermove', onPointerMove);
      window.removeEventListener('resize', onResize);
      renderer.dispose();
    }
  };
}
