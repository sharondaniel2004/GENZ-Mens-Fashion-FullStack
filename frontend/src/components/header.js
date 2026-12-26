import { cart } from '../services/cart.js';

export function renderHeader(onOpenCart) {
  const header = document.createElement('header');
  header.className = 'site-header';
  header.innerHTML = `
    <div class="container header-inner">
      <a href="#top" class="brand-mark" aria-label="GENZ Home">
        <span>GENZ</span><span class="brand-dot"></span>
      </a>
      <ul class="nav-links">
        <li><a href="#catalogue">Catalogue</a></li>
        <li><a href="#atelier">Custom Fit</a></li>
        <li><a href="#custom-stitching">Book Stitching</a></li>
        <li><a href="#contact">Contact</a></li>
        <li><a href="#admin">Admin</a></li>
      </ul>
      <div class="header-actions">
        <button class="btn btn-outline btn-sm" id="open-cart-btn" type="button">
          Enquiry Bag <span class="cart-badge" id="cart-count">${cart.getCount()}</span>
        </button>
      </div>
    </div>
  `;

  header.querySelector('#open-cart-btn').addEventListener('click', onOpenCart);
  cart.subscribe(() => {
    const badge = header.querySelector('#cart-count');
    if (badge) badge.textContent = String(cart.getCount());
  });
  return header;
}
