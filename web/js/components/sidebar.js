/*
 * Laborator 5 — Pasul 1: Sidebar / meniu lateral (modul separat).
 * Expune `window.KineticSidebar(opts)` → markup HTML.
 * Comportamentul (deschidere/închidere) este legat în js/components/layout.js.
 */
window.KineticSidebar = function KineticSidebar(opts) {
  opts = opts || {};
  var active = opts.active || '';
  var firstWorkoutId = opts.firstWorkoutId || '';

  var icons = {
    pulse: '<path d="M2.5 12h4l2.6-6.4L13 19l2.6-7h5.9"/>',
    list: '<path d="M4.5 7.5h15"/><path d="M4.5 12h15"/><path d="M4.5 16.5h9"/>',
    bars: '<path d="M6 20V12.5"/><path d="M12 20V5.5"/><path d="M18 20V9.5"/>',
    drop: '<path d="M12 3.2c3.4 4.1 6 6.7 6 9.5a6 6 0 0 1-12 0c0-2.8 2.6-5.4 6-9.5z"/>',
    user: '<circle cx="12" cy="8" r="3.3"/><path d="M5.6 20.4c0-3.5 2.9-6.3 6.4-6.3s6.4 2.8 6.4 6.3"/>'
  };

  function item(id, href, icon, label, disabled) {
    var cls = 'nav-link' + (active === id ? ' on' : '');
    var attrs = disabled
      ? 'href="#" aria-disabled="true" title="Se livrează în laboratoarele următoare"'
      : 'href="' + href + '"';
    return (
      '<a class="' + cls + '" ' + attrs + (active === id ? ' aria-current="page"' : '') + '>' +
        '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" ' +
        'stroke-linecap="round" stroke-linejoin="round">' + icons[icon] + '</svg>' +
        '<span>' + label + '</span>' +
      '</a>'
    );
  }

  var closeIcon =
    '<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" ' +
    'stroke-width="1.5" stroke-linecap="round"><path d="M6 6l12 12"/><path d="M18 6L6 18"/></svg>';

  return (
    '<div class="sidebar-head">' +
      '<span class="mark">KINETIC</span>' +
      '<button class="sidebar-close" id="sidebar-close" type="button" aria-label="Închide meniul lateral">' +
        closeIcon +
      '</button>' +
    '</div>' +
    '<nav class="nav" aria-label="Navigare principală">' +
      item('home', 'home.html', 'pulse', 'Acasă', false) +
      item('jurnal', 'index.html', 'pulse', 'Jurnal de antrenamente', false) +
      item('detaliu', 'antrenament.html?id=' + encodeURIComponent(firstWorkoutId), 'list', 'Detaliu antrenament', false) +
      item('profil', 'profile.html', 'user', 'Profil client', false) +
      item('admin', 'admin.html', 'bars', 'Panou admin', false) +
      item('statistici', 'statistici.html', 'bars', 'Statistici', false) +
      item('apa', 'apa.html', 'drop', 'Apă', false) +
    '</nav>' +
    '<div class="sidebar-foot">' +
      '<span class="k">Sursă date</span>' +
      'Array mock în <b>js/data.js</b> — se înlocuiește cu API-ul în Laboratorul 7.' +
    '</div>'
  );
};
