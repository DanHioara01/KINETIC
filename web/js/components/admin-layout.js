window.KineticAdminLayout = {
  mount: function (opts) {
    opts = opts || {};
    var sidebarRoot = document.getElementById('sidebar-root');
    var headerRoot = document.getElementById('header-root');
    var footerRoot = document.getElementById('footer-root');
    if (sidebarRoot) sidebarRoot.innerHTML = window.KineticAdminSidebar({ active: opts.active || 'dashboard' });
    if (headerRoot) headerRoot.innerHTML = window.KineticHeader();
    if (footerRoot) footerRoot.innerHTML = window.KineticFooter();

    var self = this;
    document.addEventListener('click', function (e) {
      var toggle = e.target.closest ? e.target.closest('#menu-toggle') : null;
      if (toggle) { self._open(!document.body.classList.contains('sidebar-open')); return; }
      if (e.target.closest && e.target.closest('#sidebar-close, #scrim')) { self._open(false); return; }
    });
    document.addEventListener('keydown', function (e) { if (e.key === 'Escape') self._open(false); });
    var latAcum = window.innerWidth > 960;
    self._open(latAcum);
    window.addEventListener('resize', function () {
      var lat = window.innerWidth > 960;
      if (lat !== latAcum) { latAcum = lat; self._open(lat); }
    });
  },
  _open: function (open) {
    var toggle = document.getElementById('menu-toggle');
    document.body.classList.toggle('sidebar-open', open);
    if (toggle) toggle.setAttribute('aria-expanded', open ? 'true' : 'false');
  }
};