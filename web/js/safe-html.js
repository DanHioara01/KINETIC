/*
 * Escapare la AFIȘARE (Laborator 8, control 12).
 *
 * Orice text care vine din date (mock azi, răspuns de API mâine) trece prin
 * KineticSafe.escape înainte să intre în innerHTML. Escaparea se face doar la
 * ieșire, nu și la intrare, ca valorile din bază să rămână neatinse.
 */
(function () {
  var MAP = { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' };

  function escape(value) {
    return String(value === null || value === undefined ? '' : value)
      .replace(/[&<>"']/g, function (c) { return MAP[c]; });
  }

  window.KineticSafe = { escape: escape };
})();
