import { cart } from '../services/cart.js';
import { api } from '../services/api.js';
import { buildOrderEnquiryUrl } from '../services/whatsapp.js';
import { showToast } from './toast.js';

export function createCartDrawer() {
  const overlay = document.createElement('div');
  overlay.className = 'drawer-overlay';
  overlay.id = 'cart-drawer-overlay';

  const panel = document.createElement('div');
  panel.className = 'drawer-panel';
  overlay.appendChild(panel);

  function render() {
    const items = cart.getItems();
    const total = cart.getTotal();

    panel.innerHTML = `
      <div style="display:flex; justify-content:space-between; align-items:center;">
        <div>
          <div class="eyebrow">Order Enquiry</div>
          <h2 class="display-title" style="font-size:2rem;">Your Bag</h2>
        </div>
        <button class="btn btn-ghost btn-sm" id="close-cart-btn" type="button">Close</button>
      </div>

      <div id="cart-items-list" style="display:flex; flex-direction:column; gap:14px;">
        ${items.length === 0 ? `<p style="color:var(--color-silver); font-size:0.9rem;">Your enquiry bag is empty. Select a shirt from the catalogue to start.</p>` :
          items.map(item => `
            <div class="cart-item">
              <div>
                <div style="font-weight:600;">${item.productName}</div>
                <div style="font-size:0.8rem; color:var(--color-silver);">Size: ${item.selectedSize} | Colour: ${item.selectedColour} | Qty: ${item.quantity}</div>
                <div style="font-size:0.84rem; color:var(--color-lime); margin-top:4px;">INR ${(item.price * item.quantity).toLocaleString('en-IN')}</div>
              </div>
              <button class="btn btn-ghost btn-sm" data-remove="${item.key}" type="button">Remove</button>
            </div>
          `).join('')}
      </div>

      ${items.length > 0 ? `
        <div style="border-top:1px solid var(--color-border); padding-top:14px; display:flex; justify-content:space-between; font-weight:700;">
          <span>Estimated Total</span>
          <span style="color:var(--color-lime);">INR ${total.toLocaleString('en-IN')}</span>
        </div>

        <form id="order-enquiry-form" style="display:flex; flex-direction:column; gap:12px;">
          <div class="field"><label>Full Name</label><input name="customerName" required /></div>
          <div class="field"><label>Mobile Number</label><input name="mobileNumber" required placeholder="+91 9876543210" /></div>
          <div class="field"><label>Email</label><input name="email" type="email" required /></div>
          <div class="field"><label>Notes (Optional)</label><textarea name="notes" rows="2"></textarea></div>
          <button class="btn btn-primary" type="submit">Submit Order Enquiry</button>
        </form>
        <div id="order-confirmation"></div>
      ` : ''}
    `;

    panel.querySelector('#close-cart-btn').addEventListener('click', close);
    panel.querySelectorAll('[data-remove]').forEach(btn => {
      btn.addEventListener('click', () => cart.removeItem(btn.dataset.remove));
    });

    const form = panel.querySelector('#order-enquiry-form');
    if (form) {
      form.addEventListener('submit', async (e) => {
        e.preventDefault();
        const fd = new FormData(form);
        const submitBtn = form.querySelector('button[type="submit"]');
        submitBtn.disabled = true;
        submitBtn.textContent = 'Submitting...';

        const currentItems = cart.getItems();
        try {
          const res = await api.createOrderEnquiry({
            idempotencyKey: crypto.randomUUID ? crypto.randomUUID() : String(Date.now()),
            customerName: String(fd.get('customerName')).trim(),
            mobileNumber: String(fd.get('mobileNumber')).trim(),
            email: String(fd.get('email')).trim(),
            notes: String(fd.get('notes') || '').trim(),
            items: currentItems.map(i => ({
              productId: i.productId,
              selectedSize: i.selectedSize,
              selectedColour: i.selectedColour,
              quantity: i.quantity
            }))
          });
          const data = res.data;
          const waUrl = buildOrderEnquiryUrl(data.referenceCode, currentItems, data.totalEstimatedAmount);
          cart.clear();
          const confirmEl = panel.querySelector('#order-confirmation');
          if (confirmEl) {
            confirmEl.innerHTML = `
              <div class="confirmation-box">
                <div class="eyebrow">Enquiry Saved</div>
                <p style="margin-top:6px;">Reference: <strong>${data.referenceCode}</strong></p>
                <p class="status-note">Email notification status: ${data.notificationStatus}</p>
                <a class="btn btn-outline btn-sm" style="margin-top:12px;" href="${waUrl}" target="_blank" rel="noopener">Share on WhatsApp</a>
              </div>`;
          }
          showToast(`Order enquiry ${data.referenceCode} saved.`);
        } catch (err) {
          showToast(err.message || 'Could not submit enquiry.', 'error');
        } finally {
          submitBtn.disabled = false;
          submitBtn.textContent = 'Submit Order Enquiry';
        }
      });
    }
  }

  function open() {
    render();
    overlay.classList.add('open');
  }
  function close() {
    overlay.classList.remove('open');
  }

  overlay.addEventListener('click', (e) => {
    if (e.target === overlay) close();
  });
  cart.subscribe(() => {
    if (overlay.classList.contains('open')) render();
  });

  return { element: overlay, open, close };
}
