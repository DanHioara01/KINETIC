/*
 * Laborator 5 — layout-ul comun (echivalentul lui layout.tsx din exemplu).
 * Încarcă modulele Header, Sidebar și Footer în pagină și leagă meniul lateral.
 *
 * Folosit de ambele pagini:
 *   KineticLayout.mount({ active: 'jurnal' })    → index.html
 *   KineticLayout.mount({ active: 'detaliu' })   → antrenament.html
 */
window.KineticLayout = {
  mount: function (opts) {
    opts = opts || {};

    var mock = window.KINETIC_MOCK || {};
    var antrenamente = mock.sync_antrenamente || [];
    var firstId = antrenamente.length ? antrenamente[0].uuid : '';

    var sidebarRoot = document.getElementById('sidebar-root');
    var headerRoot = document.getElementById('header-root');
    var footerRoot = document.getElementById('footer-root');

    if (sidebarRoot) {
      sidebarRoot.innerHTML = window.KineticSidebar({ active: opts.active, firstWorkoutId: firstId });
    }
    if (headerRoot) headerRoot.innerHTML = window.KineticHeader();
    if (footerRoot) footerRoot.innerHTML = window.KineticFooter();

    this._bind();
  },

  _open: function (open) {
    var toggle = document.getElementById('menu-toggle');
    document.body.classList.toggle('sidebar-open', open);
    if (toggle) toggle.setAttribute('aria-expanded', open ? 'true' : 'false');
  },

  _bind: function () {
    var self = this;

    // 1. butonul din header deschide/închide meniul lateral — fără reîncărcarea paginii
    document.addEventListener('click', function (e) {
      var toggle = e.target.closest ? e.target.closest('#menu-toggle') : null;
      if (toggle) {
        self._open(!document.body.classList.contains('sidebar-open'));
        return;
      }
      if (e.target.closest && e.target.closest('#sidebar-close, #scrim')) {
        self._open(false);
        return;
      }
      // legăturile fără pagină încă nu navighează nicăieri
      var stub = e.target.closest ? e.target.closest('.nav a[aria-disabled="true"]') : null;
      if (stub) e.preventDefault();
    });

    document.addEventListener('keydown', function (e) {
      if (e.key === 'Escape') self._open(false);
    });

    // starea inițială: meniul deschis pe ecrane late, închis pe telefon
    var latAcum = window.innerWidth > 960;
    self._open(latAcum);

    // la redimensionare se trece doar când pragul de 960px e încrucișat,
    // ca să nu-i iei utilizatorului starea aleasă la simpla glisare a ferestrei
    window.addEventListener('resize', function () {
      var lat = window.innerWidth > 960;
      if (lat !== latAcum) {
        latAcum = lat;
        self._open(lat);
      }
    });
  }
};
