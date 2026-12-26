import { api } from '../services/api.js';
import { auth } from '../services/auth.js';
import { showToast } from '../components/toast.js';

export function renderAdminView() {
  const root = document.createElement('section');
  root.className = 'admin-shell container';
  let activeTab = 'overview';

  async function render() {
    if (!auth.isAuthenticated()) {
      root.innerHTML = `
        <div class="admin-login-box">
          <div class="eyebrow">Protected Area</div>
          <h1 class="display-title" style="font-size:2.8rem; margin-top:6px;">GENZ ADMIN LOGIN</h1>
          <p class="status-note">Sign in with your BCrypt-hashed admin account (set via <code>GENZ_ADMIN_EMAIL</code> / <code>GENZ_ADMIN_PASSWORD</code>).</p>
          <form id="admin-login-form" style="display:flex; flex-direction:column; gap:14px; margin-top:24px;">
            <div class="field"><label>Email</label><input name="email" type="email" required /></div>
            <div class="field"><label>Password</label><input name="password" type="password" required /></div>
            <button class="btn btn-primary" type="submit">Sign In</button>
          </form>
          <div id="login-error" class="field-error" style="margin-top:12px;"></div>
          <a href="#top" class="btn btn-ghost btn-sm" style="margin-top:18px;">Back to Storefront</a>
        </div>
      `;
      root.querySelector('#admin-login-form').addEventListener('submit', async (e) => {
        e.preventDefault();
        const fd = new FormData(e.target);
        try {
          const res = await api.login(String(fd.get('email')), String(fd.get('password')));
          auth.setSession(res.data);
          showToast('Signed in to GENZ Admin.');
          render();
        } catch (err) {
          root.querySelector('#login-error').textContent = err.message || 'Invalid credentials';
        }
      });
      return;
    }

    const profile = auth.getProfile();
    root.innerHTML = `
      <div style="display:flex; justify-content:space-between; align-items:flex-end; flex-wrap:wrap; gap:16px; margin-bottom:24px;">
        <div>
          <div class="eyebrow">Admin Dashboard // ${profile?.email || ''}</div>
          <h1 class="display-title" style="font-size:3.2rem;">GENZ CONTROL</h1>
        </div>
        <div style="display:flex; gap:10px;">
          <a href="#top" class="btn btn-outline btn-sm">View Storefront</a>
          <button class="btn btn-ghost btn-sm" id="admin-logout-btn" type="button">Logout</button>
        </div>
      </div>

      <div class="admin-tabs">
        ${['overview', 'products', 'appointments', 'orders', 'contacts'].map(t => `
          <button type="button" class="filter-chip ${activeTab === t ? 'active' : ''}" data-tab="${t}">${t}</button>
        `).join('')}
      </div>

      <div id="admin-tab-content"><div class="api-state-box">Loading data from MySQL...</div></div>
    `;

    root.querySelector('#admin-logout-btn').addEventListener('click', () => {
      auth.clear();
      render();
    });
    root.querySelectorAll('[data-tab]').forEach(btn => {
      btn.addEventListener('click', () => {
        activeTab = btn.dataset.tab;
        render();
      });
    });

    const content = root.querySelector('#admin-tab-content');
    try {
      if (activeTab === 'overview') {
        const res = await api.getDashboard();
        const s = res.data;
        content.innerHTML = `
          <div class="kpi-grid">
            <div class="kpi-card"><div class="kpi-label">Total Products</div><div class="kpi-value">${s.totalProducts}</div></div>
            <div class="kpi-card"><div class="kpi-label">Active Products</div><div class="kpi-value">${s.activeProducts}</div></div>
            <div class="kpi-card"><div class="kpi-label">Total Appointments</div><div class="kpi-value">${s.totalAppointments}</div></div>
            <div class="kpi-card"><div class="kpi-label">Pending Appointments</div><div class="kpi-value">${s.pendingAppointments}</div></div>
            <div class="kpi-card"><div class="kpi-label">Confirmed Appointments</div><div class="kpi-value">${s.confirmedAppointments}</div></div>
            <div class="kpi-card"><div class="kpi-label">Order Enquiries</div><div class="kpi-value">${s.totalOrderEnquiries}</div></div>
          </div>
        `;
      } else if (activeTab === 'products') {
        await renderProductsTab(content);
      } else if (activeTab === 'appointments') {
        await renderAppointmentsTab(content);
      } else if (activeTab === 'orders') {
        await renderOrdersTab(content);
      } else if (activeTab === 'contacts') {
        await renderContactsTab(content);
      }
    } catch (err) {
      if (err.status === 401) {
        auth.clear();
        render();
        return;
      }
      content.innerHTML = `<div class="api-state-box" style="color:var(--color-danger);">${err.message}</div>`;
    }
  }

  async function renderProductsTab(container) {
    const res = await api.getAdminProducts();
    const products = res.data?.content || [];

    container.innerHTML = `
      <div class="form-panel" style="margin-bottom:28px;">
        <div class="eyebrow" style="margin-bottom:14px;">Add New Shirt</div>
        <form id="admin-product-form" class="form-grid">
          <div class="field"><label>Product Name *</label><input name="productName" required /></div>
          <div class="field"><label>SKU</label><input name="sku" placeholder="GNZ-OVR-101" /></div>
          <div class="field"><label>Category *</label>
            <select name="category">
              <option value="OVERSIZED">OVERSIZED</option>
              <option value="STREETWEAR">STREETWEAR</option>
              <option value="CASUAL">CASUAL</option>
              <option value="FORMAL">FORMAL</option>
              <option value="PREMIUM">PREMIUM</option>
              <option value="CUSTOM">CUSTOM</option>
            </select>
          </div>
          <div class="field"><label>Price (INR) *</label><input name="price" type="number" step="0.01" min="1" required /></div>
          <div class="field"><label>Sizes (comma-separated) *</label><input name="availableSizes" value="S,M,L,XL" required /></div>
          <div class="field"><label>Colours (comma-separated) *</label><input name="availableColours" value="Black,Off-White" required /></div>
          <div class="field full"><label>Description *</label><textarea name="description" rows="2" required></textarea></div>
          <div class="field full"><button class="btn btn-primary" type="submit">Create Product</button></div>
        </form>
      </div>
      <div class="admin-table-wrap">
        <table class="admin-table">
          <thead>
            <tr><th>Name</th><th>Category</th><th>Price</th><th>Status</th><th>Image Upload</th><th>Actions</th></tr>
          </thead>
          <tbody>
            ${products.map(p => `
              <tr>
                <td><strong>${p.productName}</strong><br/><span style="color:var(--color-silver);font-size:0.76rem;">${p.sku || ''}</span></td>
                <td>${p.category}</td>
                <td>INR ${Number(p.price).toLocaleString('en-IN')}</td>
                <td><span class="pill ${p.active ? 'ACTIVE' : 'INACTIVE'}">${p.active ? 'Active' : 'Inactive'}</span></td>
                <td><input type="file" accept="image/png,image/jpeg,image/webp" data-upload="${p.id}" style="max-width:190px;font-size:0.75rem;" /></td>
                <td>
                  <button class="btn btn-outline btn-sm" data-toggle-active="${p.id}" data-cur="${p.active}" type="button">${p.active ? 'Deactivate' : 'Activate'}</button>
                </td>
              </tr>
            `).join('')}
          </tbody>
        </table>
      </div>
    `;

    container.querySelector('#admin-product-form').addEventListener('submit', async (e) => {
      e.preventDefault();
      const fd = new FormData(e.target);
      try {
        await api.createProduct({
          productName: String(fd.get('productName')).trim(),
          sku: String(fd.get('sku') || '').trim(),
          category: String(fd.get('category')),
          price: Number(fd.get('price')),
          availableSizes: String(fd.get('availableSizes')).trim(),
          availableColours: String(fd.get('availableColours')).trim(),
          description: String(fd.get('description')).trim(),
          active: true,
          sample: false
        });
        showToast('Product created in MySQL.');
        renderProductsTab(container);
      } catch (err) {
        showToast(err.message, 'error');
      }
    });

    container.querySelectorAll('[data-upload]').forEach(input => {
      input.addEventListener('change', async () => {
        if (!input.files?.[0]) return;
        try {
          await api.uploadProductImage(input.dataset.upload, input.files[0]);
          showToast('Image uploaded.');
          renderProductsTab(container);
        } catch (err) {
          showToast(err.message, 'error');
        }
      });
    });

    container.querySelectorAll('[data-toggle-active]').forEach(btn => {
      btn.addEventListener('click', async () => {
        const id = btn.dataset.toggleActive;
        const currentlyActive = btn.dataset.cur === 'true';
        const prod = products.find(p => String(p.id) === id);
        if (!prod) return;
        try {
          await api.updateProduct(id, {
            sku: prod.sku,
            productName: prod.productName,
            description: prod.description,
            category: prod.category,
            price: prod.price,
            availableSizes: prod.availableSizes.join(','),
            availableColours: prod.availableColours.join(','),
            imageUrl: prod.imageUrl,
            sample: prod.sample,
            active: !currentlyActive
          });
          showToast('Product status updated.');
          renderProductsTab(container);
        } catch (err) {
          showToast(err.message, 'error');
        }
      });
    });
  }

  async function renderAppointmentsTab(container) {
    const res = await api.getAppointments();
    const list = res.data?.content || [];
    container.innerHTML = `
      <div class="admin-table-wrap">
        <table class="admin-table">
          <thead>
            <tr><th>Ref</th><th>Customer</th><th>Style / Date</th><th>Status</th><th>Email Status</th><th>Update</th></tr>
          </thead>
          <tbody>
            ${list.length === 0 ? `<tr><td colspan="6">No appointments yet.</td></tr>` :
              list.map(a => `
                <tr>
                  <td><strong>${a.referenceCode}</strong></td>
                  <td>${a.fullName}<br/><span style="color:var(--color-silver);">${a.mobileNumber}<br/>${a.email}</span></td>
                  <td>${a.preferredShirtStyle}<br/><span style="color:var(--color-silver);">${a.preferredDate} | ${a.preferredTime}</span></td>
                  <td><span class="pill ${a.status}">${a.status}</span></td>
                  <td><span class="pill ${a.notificationStatus}">${a.notificationStatus}</span></td>
                  <td style="display:flex; flex-direction:column; gap:6px;">
                    <select data-apt-status="${a.id}">
                      ${['PENDING', 'CONFIRMED', 'CANCELLED', 'COMPLETED'].map(s => `<option value="${s}" ${a.status === s ? 'selected' : ''}>${s}</option>`).join('')}
                    </select>
                    <button class="btn btn-outline btn-sm" data-resend="${a.id}" type="button">Retry Email</button>
                  </td>
                </tr>
              `).join('')}
          </tbody>
        </table>
      </div>
    `;

    container.querySelectorAll('[data-apt-status]').forEach(sel => {
      sel.addEventListener('change', async () => {
        try {
          await api.updateAppointmentStatus(sel.dataset.aptStatus, sel.value);
          showToast(`Appointment updated to ${sel.value}.`);
          renderAppointmentsTab(container);
        } catch (err) {
          showToast(err.message, 'error');
        }
      });
    });

    container.querySelectorAll('[data-resend]').forEach(btn => {
      btn.addEventListener('click', async () => {
        try {
          await api.resendAppointmentEmail(btn.dataset.resend);
          showToast('Email notification retried.');
          renderAppointmentsTab(container);
        } catch (err) {
          showToast(err.message, 'error');
        }
      });
    });
  }

  async function renderOrdersTab(container) {
    const res = await api.getOrders();
    const list = res.data?.content || [];
    container.innerHTML = `
      <div class="admin-table-wrap">
        <table class="admin-table">
          <thead>
            <tr><th>Ref</th><th>Customer</th><th>Items</th><th>Estimated Total</th><th>Status</th><th>Update</th></tr>
          </thead>
          <tbody>
            ${list.length === 0 ? `<tr><td colspan="6">No order enquiries yet.</td></tr>` :
              list.map(o => `
                <tr>
                  <td><strong>${o.referenceCode}</strong></td>
                  <td>${o.customerName}<br/><span style="color:var(--color-silver);">${o.mobileNumber}<br/>${o.email}</span></td>
                  <td>${(o.items || []).map(i => `${i.productName} (${i.selectedSize}, ${i.selectedColour}) x${i.quantity}`).join('<br/>')}</td>
                  <td>INR ${Number(o.totalEstimatedAmount).toLocaleString('en-IN')}</td>
                  <td><span class="pill ${o.status}">${o.status}</span></td>
                  <td>
                    <select data-ord-status="${o.id}">
                      ${['NEW', 'CONTACTED', 'CONFIRMED', 'CANCELLED', 'COMPLETED'].map(s => `<option value="${s}" ${o.status === s ? 'selected' : ''}>${s}</option>`).join('')}
                    </select>
                  </td>
                </tr>
              `).join('')}
          </tbody>
        </table>
      </div>
    `;
    container.querySelectorAll('[data-ord-status]').forEach(sel => {
      sel.addEventListener('change', async () => {
        try {
          await api.updateOrderStatus(sel.dataset.ordStatus, sel.value);
          showToast(`Order enquiry updated to ${sel.value}.`);
          renderOrdersTab(container);
        } catch (err) {
          showToast(err.message, 'error');
        }
      });
    });
  }

  async function renderContactsTab(container) {
    const res = await api.getContacts();
    const list = res.data?.content || [];
    container.innerHTML = `
      <div class="admin-table-wrap">
        <table class="admin-table">
          <thead>
            <tr><th>Ref</th><th>Name</th><th>Subject</th><th>Message</th><th>Email Status</th></tr>
          </thead>
          <tbody>
            ${list.length === 0 ? `<tr><td colspan="5">No contact enquiries yet.</td></tr>` :
              list.map(c => `
                <tr>
                  <td><strong>${c.referenceCode}</strong></td>
                  <td>${c.fullName}<br/><span style="color:var(--color-silver);">${c.email}</span></td>
                  <td>${c.subject}</td>
                  <td>${c.message}</td>
                  <td><span class="pill ${c.notificationStatus}">${c.notificationStatus}</span></td>
                </tr>
              `).join('')}
          </tbody>
        </table>
      </div>
    `;
  }

  render();
  return root;
}
