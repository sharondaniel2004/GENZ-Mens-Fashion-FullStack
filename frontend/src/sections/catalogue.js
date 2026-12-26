import { api } from '../services/api.js';
import { openProductModal } from '../components/productModal.js';
import { cart } from '../services/cart.js';
import { showToast } from '../components/toast.js';

const CATEGORIES = [
  { key: 'ALL', label: 'All Shirts' },
  { key: 'CASUAL', label: 'Casual Shirts' },
  { key: 'OVERSIZED', label: 'Oversized Shirts' },
  { key: 'STREETWEAR', label: 'Streetwear' },
  { key: 'FORMAL', label: 'Formal Shirts' },
  { key: 'PREMIUM', label: 'Premium Shirts' },
  { key: 'CUSTOM', label: 'Custom Designs' }
];

export function renderCatalogue() {
  const section = document.createElement('section');
  section.id = 'catalogue';
  section.className = 'section';
  section.innerHTML = `
    <div class="container">
      <div class="section-header">
        <div>
          <div class="eyebrow">Live MySQL Catalogue</div>
          <h2 class="section-title">ORIGINAL SHIRTS</h2>
        </div>
        <p class="section-subtitle">
          Products are fetched dynamically from the Java Spring Boot REST API. Sample entries are clearly marked and editable inside the Admin Dashboard.
        </p>
      </div>
      <div class="filter-bar" id="category-filters">
        ${CATEGORIES.map(c => `
          <button type="button" class="filter-chip ${c.key === 'ALL' ? 'active' : ''}" data-cat="${c.key}">${c.label}</button>
        `).join('')}
      </div>
      <div class="product-grid" id="product-grid">
        <div class="api-state-box">Loading catalogue from Spring Boot backend...</div>
      </div>
    </div>
  `;

  const grid = section.querySelector('#product-grid');

  async function loadProducts(category = 'ALL') {
    grid.innerHTML = `<div class="api-state-box">Loading ${category === 'ALL' ? 'all active shirts' : category}...</div>`;
    try {
      const res = category === 'ALL'
        ? await api.getProducts(0, 24)
        : await api.getProductsByCategory(category, 0, 24);
      const products = res.data?.content || [];

      if (products.length === 0) {
        grid.innerHTML = `<div class="api-state-box">No active products found in this category yet. Add shirts from the Admin Dashboard.</div>`;
        return;
      }

      grid.innerHTML = '';
      products.forEach((p) => {
        const card = document.createElement('article');
        card.className = 'product-card';
        const imgUrl = p.imageUrl || '/images/shirt-oversized.svg';
        card.innerHTML = `
          <div class="product-media">
            <img src="${imgUrl}" alt="${p.productName}" loading="lazy" />
            ${p.sample ? `<span class="sample-tag">Sample Dev Entry</span>` : ''}
          </div>
          <div class="product-body">
            <div class="product-meta">
              <span class="product-cat">${p.category}</span>
              <span class="product-price">INR ${Number(p.price).toLocaleString('en-IN')}</span>
            </div>
            <h3 class="product-name">${p.productName}</h3>
            <p class="product-desc">${p.description}</p>
            <div class="product-actions">
              <button class="btn btn-primary btn-sm" data-view="${p.id}" type="button">Select Fit</button>
              <button class="btn btn-outline btn-sm" data-quick="${p.id}" type="button">Quick Add</button>
            </div>
          </div>
        `;
        card.querySelector('[data-view]').addEventListener('click', () => openProductModal(p));
        card.querySelector('[data-quick]').addEventListener('click', () => {
          const size = p.availableSizes?.[0] || 'Standard';
          const colour = p.availableColours?.[0] || 'Black';
          cart.addItem(p, size, colour, 1);
          showToast(`Added ${p.productName} (${size}, ${colour}) to bag.`);
        });
        grid.appendChild(card);
      });
    } catch (err) {
      grid.innerHTML = `
        <div class="api-state-box">
          <div class="eyebrow" style="color:var(--color-danger);">Backend API Unreachable</div>
          <p style="margin-top:10px;">Start the Spring Boot backend on <code>http://localhost:8080</code> with MySQL running, then refresh to load live products.</p>
          <p style="margin-top:6px; font-size:0.8rem;">Detail: ${err.message}</p>
        </div>
      `;
    }
  }

  section.querySelectorAll('.filter-chip').forEach(btn => {
    btn.addEventListener('click', () => {
      section.querySelectorAll('.filter-chip').forEach(b => b.classList.remove('active'));
      btn.classList.add('active');
      loadProducts(btn.dataset.cat);
    });
  });

  loadProducts('ALL');
  return section;
}
