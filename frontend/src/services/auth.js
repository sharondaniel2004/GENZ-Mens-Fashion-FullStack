export const auth = {
  getToken: () => localStorage.getItem('genz_admin_token') || '',
  getProfile: () => {
    try {
      return JSON.parse(localStorage.getItem('genz_admin_profile') || 'null');
    } catch {
      return null;
    }
  },
  setSession(authResponse) {
    localStorage.setItem('genz_admin_token', authResponse.token);
    localStorage.setItem('genz_admin_profile', JSON.stringify({
      email: authResponse.email,
      fullName: authResponse.fullName,
      role: authResponse.role
    }));
  },
  clear() {
    localStorage.removeItem('genz_admin_token');
    localStorage.removeItem('genz_admin_profile');
  },
  isAuthenticated() {
    return Boolean(this.getToken());
  }
};
