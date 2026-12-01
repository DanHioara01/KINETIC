window.KineticAdminSidebar = function KineticAdminSidebar(opts) {
  opts = opts || {};
  var active = opts.active || 'dashboard';
  function item(id, label) {
    return '<a href="#' + id + '" data-admin-nav="' + id + '" class="' + (active === id ? 'on' : '') + '">' + label + '</a>';
  }
  return (
    '<div class="sidebar-head">' +
      '<span class="mark">ADMIN</span>' +
      '<button class="sidebar-close" id="sidebar-close" type="button" aria-label="Închide meniul lateral">' +
        '<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"><path d="M6 6l12 12"/><path d="M18 6L6 18"/></svg>' +
      '</button>' +
    '</div>' +
    '<nav class="nav" aria-label="Navigare admin">' +
      item('dashboard', 'Dashboard') +
      item('utilizatori', 'Utilizatori') +
      item('antrenamente', 'Antrenamente') +
      item('exercitii', 'Exerciții') +
      item('rapoarte', 'Rapoarte') +
    '</nav>' +
    '<div class="sidebar-foot">' +
      '<span class="k">Zonă privată</span>' +
      'Panou de administrare (mock)' +
    '</div>'
  );
};