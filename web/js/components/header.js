/*
 * Laborator 5 — Pasul 1: Header (modul separat).
 * Expune `window.KineticHeader`, folosit de layout-ul comun (js/components/layout.js).
 */
window.KineticHeader = function KineticHeader() {
  var menuIcon =
    '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" ' +
    'stroke-width="1.5" stroke-linecap="round"><path d="M4 8.5h16"/><path d="M4 15.5h16"/></svg>';

  return (
    '<header class="appbar">' +
      '<div class="left">' +
        '<button class="menu-btn" id="menu-toggle" type="button" aria-label="Deschide meniul lateral" ' +
          'aria-controls="sidebar-root" aria-expanded="false">' + menuIcon + '</button>' +
        '<a class="wordmark" href="index.html">KINETIC</a>' +
      '</div>' +
      '<div class="avatar" title="Andrei — utilizator mock">AH</div>' +
    '</header>'
  );
};
