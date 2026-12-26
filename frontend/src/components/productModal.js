import { cart } from '../services/cart.js';
import { buildProductEnquiryUrl } from '../services/whatsapp.js';
import { showToast } from './toast.js';

export function openProductModal(product) {
  let overlay = document.getElementById('product-modal-overlay');
  if (!overlay) {
    overlay = document.createElement('div');
    overlay.id = 'product-modal-overlay';
    overlay.className = 'overlay';
    document.body.appendChild(overlay);
  }

  const sizes = product.availableSizes?.length ? product.availableSizes : ['Standard'];
  const colours = product.availableColours?.length ? product.availableColours : ['Black'];
  const imgSrc = product.imageUrl || '/images/shirt-oversized.svg';

  overlay.innerHTML = `
    <div class="modal-card" role="dialog" aria-modal="true" aria-label="${product.productName}">
      <div style="background:var(--color-graphite); min-height:360px;">
        <img src="${imgSrc}" alt="${product.productName}" style="width:100%; height:100%; object-fit:cover;" />
      </div>
      <div class="modal-body">
        <div style="display:flex; justify-content:space-between; align-items:center;">
          <span class="eyebrow">${product.category}${product.sample ? ' // SAMPLE' : ''}</span>
          <button class="btn btn-ghost btn-sm" id="close-modal-btn" type="button">Close</button>
        </div>
        <h2 class="display-title" style="font-size:2.4rem;">${product.productName}</h2>
        <div style="font-size:1.25rem; font-weight:700; color:var(--color-lime);">INR ${Number(product.price).toLocaleString('en-IN')}</div>
        <p style="color:var(--color-silver); font-size:0.92rem;">${product.description}</p>

        <div class="field">
          <label for="modal-size">Size</label>
          <select id="modal-size">${sizes.map(s => `<option value="${s}">${s}</option>`).join('')}</select>
        </div>
        <div class="field">
          <label for="modal-colour">Colour</label>
          <select id="modal-colour">${colours.map(c => `<option value="${c}">${c}</option>`).join('')}</select>
        </div>
        <div class="field">
          <label for="modal-qty">Quantity</label>
          <input id="modal-qty" type="number" min="1" max="50" value="1" />
        </div>

        <div style="display:flex; flex-direction:column; gap:10px; margin-top:8px;">
          <button class="btn btn-primary" id="modal-add-btn" type="button">Add to Enquiry Bag</button>
          <a class="btn btn-outline" id="modal-wa-btn" target="_blank" rel="noopener">Enquire on WhatsApp</a>
        </div>
        <p style="font-size:0.75rem; color:var(--color-silver);">WhatsApp opens with a prefilled message; tap Send inside WhatsApp to deliver it.</p>
      </div>
    </div>
  `;

  const sizeEl = overlay.querySelector('#modal-size');
  const colourEl = overlay.querySelector('#modal-colour');
  const qtyEl = overlay.querySelector('#modal-qty');
  const waBtn = overlay.querySelector('#modal-wa-btn');

  const syncWa = () => {
    waBtn.href = buildProductEnquiryUrl(product, sizeEl.value, colourEl.value, Number(qtyEl.value) || 1);
  };
  sizeEl.addEventListener('change', syncWa);
  colourEl.addEventListener('change', syncWa);
  qtyEl.addEventListener('input', syncWa);
  syncWa();

  overlay.querySelector('#modal-add-btn').addEventListener('click', () => {
    const qty = Math.max(1, Math.min(50, Number(qtyEl.value) || 1));
    cart.addItem(product, sizeEl.value, colourEl.value, qty);
    showToast(`Added ${product.productName} (${sizeEl.value}) to enquiry bag.`);
    overlay.classList.remove('open');
  });

  overlay.querySelector('#close-modal-btn').addEventListener('click', () => overlay.classList.remove('open'));
  overlay.addEventListener('click', (e) => {
    if (e.target === overlay) overlay.classList.remove('open');
  }, { once: true });

  overlay.classList.add('open');
}
