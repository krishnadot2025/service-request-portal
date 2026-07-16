/* Shared API helper for Service Request Portal */

const API_BASE = '/api';

function getUser() {
  return JSON.parse(localStorage.getItem('srp_user') || 'null');
}

function getToken() {
  const u = getUser();
  return u ? u.token : null;
}

function requireAuth(expectedRole) {
  const u = getUser();
  if (!u) { window.location.href = '/'; return null; }
  if (expectedRole && u.role !== expectedRole) {
    const routes = { ADMIN: '/admin.html', HOD: '/hod.html', STAFF: '/staff.html', MAINTENANCE: '/maintenance.html' };
    window.location.href = routes[u.role] || '/';
    return null;
  }
  return u;
}

async function apiFetch(path, options = {}) {
  const token = getToken();
  const headers = { 'Authorization': `Bearer ${token}`, ...options.headers };
  if (!(options.body instanceof FormData)) {
    headers['Content-Type'] = 'application/json';
  }
  const res = await fetch(API_BASE + path, { ...options, headers });
  if (res.status === 401) { localStorage.removeItem('srp_user'); window.location.href = '/'; return null; }
  return res;
}

async function apiGet(path) {
  const res = await apiFetch(path);
  return res.ok ? res.json() : null;
}

async function apiPost(path, body) {
  const res = await apiFetch(path, { method: 'POST', body: JSON.stringify(body) });
  return { ok: res.ok, data: await res.json() };
}

async function apiPut(path, body) {
  const res = await apiFetch(path, { method: 'PUT', body: JSON.stringify(body) });
  return { ok: res.ok, data: await res.json() };
}

async function apiDelete(path) {
  const res = await apiFetch(path, { method: 'DELETE' });
  try {
    const data = await res.json();
    return { ok: res.ok, data };
  } catch {
    return { ok: res.ok, data: {} };
  }
}

function logout() {
  localStorage.removeItem('srp_user');
  window.location.href = '/index.html';
}

/* Toast notifications */
function showToast(message, type = 'info') {
  const container = document.getElementById('toastContainer');
  const icons = { success: '✅', error: '❌', info: 'ℹ️', warning: '⚠️' };
  const toast = document.createElement('div');
  toast.className = `toast ${type}`;
  toast.innerHTML = `<span>${icons[type] || 'ℹ️'}</span><span>${message}</span>`;
  container.appendChild(toast);
  setTimeout(() => { toast.style.opacity = '0'; toast.style.transition = 'opacity 0.3s'; setTimeout(() => toast.remove(), 300); }, 4000);
}

/* Format helpers */
function formatDate(dt) {
  if (!dt) return '—';
  return new Date(dt).toLocaleString('en-IN', { day: '2-digit', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit' });
}

function statusBadge(status) {
  return `<span class="badge-status status-${status}">${status.replace('_', ' ')}</span>`;
}

function priorityBadge(priority) {
  return `<span class="badge-status priority-${priority}">${priority}</span>`;
}

function timeAgo(dtStr) {
  const dt = new Date(dtStr);
  const diff = (Date.now() - dt.getTime()) / 1000;
  if (diff < 60) return 'just now';
  if (diff < 3600) return Math.floor(diff/60) + 'm ago';
  if (diff < 86400) return Math.floor(diff/3600) + 'h ago';
  return Math.floor(diff/86400) + 'd ago';
}

/* Notification polling */
let notifInterval = null;

function startNotifPolling(badgeEl) {
  const poll = async () => {
    const res = await apiGet('/notifications/unread-count');
    if (res && res.count > 0) {
      badgeEl.textContent = res.count;
      badgeEl.style.display = 'block';
    } else {
      badgeEl.style.display = 'none';
    }
  };
  poll();
  notifInterval = setInterval(poll, 10000);
}

/* Init sidebar user info */
function initSidebar(user) {
  const avatar = document.getElementById('sidebarAvatar');
  const userName = document.getElementById('sidebarName');
  const userRole = document.getElementById('sidebarRole');
  if (avatar) avatar.textContent = user.name.charAt(0).toUpperCase();
  if (userName) userName.textContent = user.name;
  if (userRole) userRole.textContent = user.role + (user.departmentName ? ' · ' + user.departmentName : '');
}
