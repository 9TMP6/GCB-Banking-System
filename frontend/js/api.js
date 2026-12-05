(() => {
  const API_BASE_URL = `http://${window.location.hostname}:8080/api/v1`;

  const STORAGE_KEYS = {
    ACCESS: 'accessToken',
    REFRESH: 'refreshToken',
    ACCOUNT: 'numberAccount',
  };

  let isRefreshing = false;
  let refreshQueue = [];

  function flushRefreshQueue(error, newAccessToken = null) {
    refreshQueue.forEach(({ resolve, reject }) => {
      if (error) reject(error);
      else resolve(newAccessToken);
    });
    refreshQueue = [];
  }

  function getAccessToken() {
    return localStorage.getItem(STORAGE_KEYS.ACCESS);
  }

  function getRefreshToken() {
    return localStorage.getItem(STORAGE_KEYS.REFRESH);
  }

  function getStoredAccountNumber() {
    return localStorage.getItem(STORAGE_KEYS.ACCOUNT);
  }

  function saveSession(data = {}) {
    const access = data.token || data.accessToken;
    if (access) localStorage.setItem(STORAGE_KEYS.ACCESS, access);
    if (data.refreshToken) localStorage.setItem(STORAGE_KEYS.REFRESH, data.refreshToken);
    if (data.numberAccount) localStorage.setItem(STORAGE_KEYS.ACCOUNT, data.numberAccount);
  }

  function clearSession() {
    localStorage.removeItem(STORAGE_KEYS.ACCESS);
    localStorage.removeItem(STORAGE_KEYS.REFRESH);
    localStorage.removeItem(STORAGE_KEYS.ACCOUNT);
  }

  function parseJwt(token) {
    try {
      const part = token.split('.')[1];
      if (!part) return null;
      const base64 = part.replace(/-/g, '+').replace(/_/g, '/');
      const padded = base64.padEnd(base64.length + ((4 - (base64.length % 4)) % 4), '=');
      const json = decodeURIComponent(
        atob(padded)
          .split('')
          .map((c) => '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2))
          .join('')
      );
      return JSON.parse(json);
    } catch {
      return null;
    }
  }

  function getSessionInfo() {
    const token = getAccessToken();
    if (!token) return null;
    const payload = parseJwt(token);
    if (!payload) return null;
    return {
      numberAccount: payload.sub || getStoredAccountNumber() || '',
      role: String(payload.role || 'USER').replace(/^ROLE_/, ''),
      exp: payload.exp || 0,
    };
  }

  function isSessionValid(session = getSessionInfo()) {
    if (!session || !session.numberAccount) return false;
    if (!session.exp) return true;
    return session.exp * 1000 > Date.now() + 5000;
  }

  function isLoginPage() {
    const path = window.location.pathname.toLowerCase();
    return path.endsWith('index.html') || path.endsWith('/');
  }

  function redirectToLogin() {
    clearSession();
    if (!isLoginPage()) {
      window.location.href = 'index.html';
    }
  }

  function extractErrorMessage(payload, fallback = 'Đã xảy ra lỗi kết nối máy chủ.') {
    if (!payload) return fallback;
    if (Array.isArray(payload.data) && payload.data.length > 0) {
      return payload.data.join(' • ');
    }
    if (typeof payload.message === 'string' && payload.message.trim()) {
      return payload.message;
    }
    return fallback;
  }

  async function performTokenRefresh() {
    const refreshToken = getRefreshToken();
    if (!refreshToken) {
      throw new Error('Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.');
    }

    const response = await fetch(`${API_BASE_URL}/auth/refresh`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ refreshToken }),
    });

    let payload = null;
    try {
      payload = await response.json();
    } catch {
      payload = null;
    }

    if (!response.ok || !payload?.data?.token) {
      throw new Error(extractErrorMessage(payload, 'Phiên đăng nhập đã hết hạn.'));
    }

    saveSession(payload.data);
    return payload.data.token;
  }

  /**
   * Single-flight locked refresh: concurrent callers share the exact same /auth/refresh request.
   */
  async function refreshSession() {
    if (isRefreshing) {
      return new Promise((resolve, reject) => {
        refreshQueue.push({ resolve, reject });
      });
    }

    isRefreshing = true;
    try {
      const newToken = await performTokenRefresh();
      flushRefreshQueue(null, newToken);
      return newToken;
    } catch (err) {
      flushRefreshQueue(err, null);
      clearSession();
      throw err;
    } finally {
      isRefreshing = false;
    }
  }

  /**
   * Ensures an active session: if frontend sees user is logged out (missing/expired accessToken)
   * while refreshToken still exists, silently exchanges refreshToken for a new session.
   */
  async function ensureSession({ redirectOnFail = true } = {}) {
    const current = getSessionInfo();
    if (isSessionValid(current)) {
      return current;
    }

    if (getRefreshToken()) {
      try {
        await refreshSession();
        const restored = getSessionInfo();
        if (restored && restored.numberAccount) {
          return restored;
        }
      } catch {
        if (redirectOnFail) redirectToLogin();
        else clearSession();
        return null;
      }
    }

    if (redirectOnFail) redirectToLogin();
    else clearSession();
    return null;
  }

  /**
   * Centralized API wrapper:
   * 1. Proactively refreshes if accessToken is missing/expired while refreshToken exists.
   * 2. Reactively refreshes & retries once on 401 Unauthorized using single-flight lock.
   */
  async function apiFetch(endpoint, options = {}) {
    const { skipAuth = false, _retry = false, headers = {}, ...rest } = options;
    const url = endpoint.startsWith('http') ? endpoint : `${API_BASE_URL}${endpoint}`;

    const isAuthEndpoint =
      endpoint.startsWith('/auth/login') ||
      endpoint.startsWith('/auth/refresh') ||
      endpoint.startsWith('/auth/logout') ||
      endpoint.startsWith('/accounts/register');

    if (!skipAuth && !isAuthEndpoint && !_retry && !isSessionValid() && getRefreshToken()) {
      try {
        await refreshSession();
      } catch (err) {
        redirectToLogin();
        throw err;
      }
    }

    const reqHeaders = {
      'Content-Type': 'application/json',
      ...headers,
    };

    if (!skipAuth) {
      const token = getAccessToken();
      if (token) {
        reqHeaders['Authorization'] = `Bearer ${token}`;
      }
    }

    let response;
    try {
      response = await fetch(url, {
        ...rest,
        headers: reqHeaders,
      });
    } catch {
      throw new Error('Không thể kết nối máy chủ GCB (http://localhost:8080). Kiểm tra Backend & CORS.');
    }

    if (response.status === 401 && !skipAuth && !_retry && !isAuthEndpoint) {
      try {
        const newToken = await refreshSession();
        return apiFetch(endpoint, {
          ...options,
          _retry: true,
          headers: { ...headers, Authorization: `Bearer ${newToken}` },
        });
      } catch (err) {
        redirectToLogin();
        throw err;
      }
    }

    let payload = null;
    try {
      payload = await response.json();
    } catch {
      payload = null;
    }

    if (!response.ok) {
      const error = new Error(extractErrorMessage(payload, `Lỗi máy chủ (HTTP ${response.status})`));
      error.status = response.status;
      error.code = payload?.code;
      error.payload = payload;
      throw error;
    }

    return payload;
  }

  async function logout() {
    const refreshToken = getRefreshToken();
    try {
      if (refreshToken) {
        await fetch(`${API_BASE_URL}/auth/logout`, {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ refreshToken }),
        });
      }
    } catch {
      // Always wipe local tokens even if server is unreachable
    } finally {
      clearSession();
      window.location.href = 'index.html';
    }
  }

  // Auto-recover session when tab regains focus or another tab updates/clears accessToken while refreshToken remains
  async function autoRecoverIfLoggedOut() {
    if (isSessionValid() || !getRefreshToken()) return;
    const restored = await ensureSession({ redirectOnFail: !isLoginPage() });
    if (restored && isLoginPage()) {
      window.location.href = restored.role === 'ADMIN' ? 'admin.html' : 'dashboard.html';
    }
  }

  if (typeof document !== 'undefined') {
    document.addEventListener('visibilitychange', () => {
      if (document.visibilityState === 'visible') {
        autoRecoverIfLoggedOut();
      }
    });
  }

  if (typeof window !== 'undefined' && typeof window.addEventListener === 'function') {
    window.addEventListener('storage', (e) => {
      if (e.key === STORAGE_KEYS.ACCESS && !e.newValue && getRefreshToken()) {
        autoRecoverIfLoggedOut();
      }
    });
  }

  function showToast(message, type = 'info') {
    let container = document.getElementById('toast-container');
    if (!container) {
      container = document.createElement('div');
      container.id = 'toast-container';
      container.setAttribute('aria-live', 'polite');
      document.body.appendChild(container);
    }

    const styles = {
      success: 'border-[#D4FF24]/60 bg-[#060a13]/95 text-slate-100',
      error: 'border-rose-500/60 bg-[#060a13]/95 text-rose-100',
      info: 'border-[#1558C9]/70 bg-[#060a13]/95 text-slate-100',
    };

    const icons = {
      success: `<svg class="w-5 h-5 text-[#D4FF24] shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><path stroke-linecap="round" stroke-linejoin="round" d="M9 12.75L11.25 15 15 9.75M21 12a9 9 0 11-18 0 9 9 0 0118 0z"/></svg>`,
      error: `<svg class="w-5 h-5 text-rose-400 shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><path stroke-linecap="round" stroke-linejoin="round" d="M12 9v3.75m9-.75a9 9 0 11-18 0 9 9 0 0118 0zm-9 3.75h.008v.008H12v-.008z"/></svg>`,
      info: `<svg class="w-5 h-5 text-[#1558C9] shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><path stroke-linecap="round" stroke-linejoin="round" d="M11.25 11.25l.041-.02a.75.75 0 011.063.852l-.708 2.836a.75.75 0 001.063.853l.041-.021M21 12a9 9 0 11-18 0 9 9 0 0118 0zm-9-3.75h.008v.008H12V8.25z"/></svg>`,
    };

    const el = document.createElement('div');
    el.setAttribute('role', 'status');
    el.className = `toast-item flex items-start gap-3 px-4 py-3 rounded-xl border shadow-2xl backdrop-blur-md text-sm ${styles[type] || styles.info}`;
    el.innerHTML = `${icons[type] || icons.info}<span class="leading-snug flex-1"></span>`;
    el.querySelector('span').textContent = message;

    container.appendChild(el);
    setTimeout(() => {
      el.style.opacity = '0';
      el.style.transition = 'opacity 200ms ease';
      setTimeout(() => el.remove(), 220);
    }, 4200);
  }

  function formatVND(value) {
    if (value === null || value === undefined || Number.isNaN(Number(value))) return '—';
    return new Intl.NumberFormat('vi-VN', {
      style: 'currency',
      currency: 'VND',
      maximumFractionDigits: 0,
    }).format(Number(value));
  }

  function formatDateTime(iso) {
    if (!iso) return '—';
    const d = new Date(iso);
    if (Number.isNaN(d.getTime())) return String(iso);
    return new Intl.DateTimeFormat('vi-VN', {
      dateStyle: 'short',
      timeStyle: 'short',
    }).format(d);
  }

  function formatCardNumber(num) {
    if (!num) return '•••• •••• •••• ••••';
    return String(num).replace(/(.{4})/g, '$1 ').trim();
  }

  function escapeHtml(str) {
    return String(str ?? '')
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;')
      .replace(/'/g, '&#39;');
  }

  window.GCB = {
    API_BASE_URL,
    getAccessToken,
    getRefreshToken,
    getStoredAccountNumber,
    saveSession,
    clearSession,
    parseJwt,
    getSessionInfo,
    isSessionValid,
    refreshSession,
    ensureSession,
    redirectToLogin,
    extractErrorMessage,
    apiFetch,
    logout,
    showToast,
    formatVND,
    formatDateTime,
    formatCardNumber,
    escapeHtml,
  };
})();
