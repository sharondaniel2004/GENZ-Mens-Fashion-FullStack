import './styles/tokens.css';
import './styles/global.css';
import './styles/admin.css';

import { renderHeader } from './components/header.js';
import { renderFooter } from './components/footer.js';
import { createCartDrawer } from './components/cartDrawer.js';
import { renderHero } from './sections/hero.js';
import { renderEditorial } from './sections/editorial.js';
import { renderCatalogue } from './sections/catalogue.js';
import { renderCustomStitching } from './sections/customStitching.js';
import { renderContact } from './sections/contact.js';
import { renderAdminView } from './admin/adminApp.js';
import { initShirtScene } from './three/shirtScene.js';
import { initScrollAnimations } from './animations/scroll.js';

const app = document.getElementById('app');
const drawer = createCartDrawer();
let activeHeroScene = null;
let activeLenis = null;

function mount() {
  if (activeHeroScene) {
    activeHeroScene.destroy();
    activeHeroScene = null;
  }
  if (activeLenis) {
    activeLenis.destroy();
    activeLenis = null;
  }

  app.innerHTML = '';
  const isAdminRoute = window.location.hash === '#admin';

  app.appendChild(renderHeader(() => drawer.open()));
  const main = document.createElement('main');
  main.id = 'top';

  if (isAdminRoute) {
    main.appendChild(renderAdminView());
    app.appendChild(main);
  } else {
    main.appendChild(renderHero());
    main.appendChild(renderEditorial());
    main.appendChild(renderCatalogue());
    main.appendChild(renderCustomStitching());
    main.appendChild(renderContact());
    app.appendChild(main);
    app.appendChild(renderFooter());

    const canvasWrap = document.getElementById('hero-canvas-wrap');
    activeHeroScene = initShirtScene(canvasWrap);
    activeLenis = initScrollAnimations(activeHeroScene);
  }

  if (!document.getElementById('cart-drawer-overlay')) {
    document.body.appendChild(drawer.element);
  }
}

window.addEventListener('hashchange', () => {
  if (window.location.hash === '#admin' || document.querySelector('.admin-shell')) {
    mount();
    window.scrollTo({ top: 0 });
  }
});

mount();
