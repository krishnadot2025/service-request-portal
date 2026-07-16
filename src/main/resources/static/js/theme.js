/* ── Theme Toggle Utility ── */
(function () {
  // Apply saved theme immediately to avoid flash
  const saved = localStorage.getItem('srp_theme') || 'light';
  document.documentElement.setAttribute('data-theme', saved);

  window.initThemeToggle = function (btnId) {
    const btn = document.getElementById(btnId);
    if (!btn) return;
    function update(theme) {
      document.documentElement.setAttribute('data-theme', theme);
      btn.textContent = theme === 'dark' ? '☀️' : '🌙';
      btn.title = theme === 'dark' ? 'Switch to Light Mode' : 'Switch to Dark Mode';
      localStorage.setItem('srp_theme', theme);
    }
    update(saved);
    btn.addEventListener('click', function () {
      const current = document.documentElement.getAttribute('data-theme');
      update(current === 'dark' ? 'light' : 'dark');
    });
  };
})();
