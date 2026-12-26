const STORAGE_KEY = 'genz_enquiry_cart_v1';
const listeners = new Set();

function load() {
  try {
    return JSON.parse(localStorage.getItem(STORAGE_KEY) || '[]');
  } catch {
    return [];
  }
}

function save(items) {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(items));
  listeners.forEach(fn => fn(items));
}

export const cart = {
  getItems: () => load(),
  getCount: () => load().reduce((sum, i) => sum + i.quantity, 0),
  getTotal: () => load().reduce((sum, i) => sum + (Number(i.price) * i.quantity), 0),
  subscribe: (fn) => {
    listeners.add(fn);
    return () => listeners.delete(fn);
  },
  addItem(product, selectedSize, selectedColour, quantity = 1) {
    const items = load();
    const key = `${product.id}_${selectedSize}_${selectedColour}`;
    const existing = items.find(i => i.key === key);
    if (existing) {
      existing.quantity += quantity;
    } else {
      items.push({
        key,
        productId: product.id,
        productName: product.productName,
        price: Number(product.price),
        imageUrl: product.imageUrl || '/images/shirt-oversized.svg',
        selectedSize,
        selectedColour,
        quantity
      });
    }
    save(items);
  },
  removeItem(key) {
    save(load().filter(i => i.key !== key));
  },
  clear() {
    save([]);
  }
};
