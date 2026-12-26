const API_BASE = import.meta.env.VITE_API_BASE_URL || '/api';

export function getAuthToken() {
  return localStorage.getItem('genz_admin_token') || '';
}

async function request(path, options = {}) {
  const headers = new Headers(options.headers || {});
  const isFormData = options.body instanceof FormData;
  if (!isFormData && !headers.has('Content-Type')) {
    headers.set('Content-Type', 'application/json');
  }
  const token = getAuthToken();
  if (token && !headers.has('Authorization')) {
    headers.set('Authorization', `Bearer ${token}`);
  }

  const res = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers
  });

  let payload = null;
  const text = await res.text();
  if (text) {
    try {
      payload = JSON.parse(text);
    } catch {
      payload = { success: false, message: text };
    }
  }

  if (!res.ok) {
    const err = new Error(payload?.message || `Request failed (${res.status})`);
    err.status = res.status;
    err.details = payload?.data || null;
    throw err;
  }
  return payload;
}

export const api = {
  // Public
  getProducts: (page = 0, size = 24, search = '') =>
    request(`/products?page=${page}&size=${size}${search ? `&search=${encodeURIComponent(search)}` : ''}`),
  getProductsByCategory: (category, page = 0, size = 24) =>
    request(`/products/category/${encodeURIComponent(category)}?page=${page}&size=${size}`),
  getProductById: (id) => request(`/products/${id}`),
  createAppointment: (data) =>
    request('/appointments', { method: 'POST', body: JSON.stringify(data) }),
  createOrderEnquiry: (data) =>
    request('/orders/enquiry', { method: 'POST', body: JSON.stringify(data) }),
  submitContact: (data) =>
    request('/contact', { method: 'POST', body: JSON.stringify(data) }),

  // Admin Auth
  login: (email, password) =>
    request('/auth/login', { method: 'POST', body: JSON.stringify({ email, password }) }),

  // Admin Dashboard
  getDashboard: () => request('/admin/dashboard'),
  getAdminProducts: (page = 0, size = 50) => request(`/admin/products?page=${page}&size=${size}`),
  createProduct: (data) => request('/admin/products', { method: 'POST', body: JSON.stringify(data) }),
  updateProduct: (id, data) => request(`/admin/products/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
  deleteProduct: (id, hard = false) => request(`/admin/products/${id}?hard=${hard}`, { method: 'DELETE' }),
  uploadProductImage: (id, file) => {
    const fd = new FormData();
    fd.append('file', file);
    return request(`/admin/products/${id}/images`, { method: 'POST', body: fd });
  },
  getAppointments: (status = '', q = '') => {
    const params = new URLSearchParams({ size: '50' });
    if (status) params.set('status', status);
    if (q) params.set('q', q);
    return request(`/admin/appointments?${params.toString()}`);
  },
  updateAppointmentStatus: (id, status) =>
    request(`/admin/appointments/${id}/status`, { method: 'PUT', body: JSON.stringify({ status }) }),
  resendAppointmentEmail: (id) =>
    request(`/admin/appointments/${id}/resend-email`, { method: 'POST' }),
  getOrders: (status = '') =>
    request(`/admin/orders?size=50${status ? `&status=${encodeURIComponent(status)}` : ''}`),
  updateOrderStatus: (id, status) =>
    request(`/admin/orders/${id}/status`, { method: 'PUT', body: JSON.stringify({ status }) }),
  getContacts: () => request('/admin/contacts?size=50')
};
