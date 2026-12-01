/*
 * Laborator 6 — feedback vizual: ferestre modale de confirmare și alerte de succes.
 * Expune `window.KineticModal`:
 *   .alert({ title, message, type })   -> promisiune rezolvată la închidere
 *   .confirm({ title, message })       -> promisiune boolean
 */
(function () {
  function ensureRoot() {
    var root = document.getElementById('modal-root');
    if (!root) {
      root = document.createElement('div');
      root.id = 'modal-root';
      document.body.appendChild(root);
    }
    return root;
  }

  function render(html) {
    var root = ensureRoot();
    root.innerHTML = html;
    // animație de intrare
    requestAnimationFrame(function () {
      var overlay = root.querySelector('.modal-overlay');
      if (overlay) overlay.classList.add('is-open');
    });
  }

  function close() {
    var root = document.getElementById('modal-root');
    if (root) root.innerHTML = '';
  }

  window.KineticModal = {
    alert: function (opts) {
      opts = opts || {};
      var type = opts.type || 'success';
      var icon = type === 'error' ? '!' : (type === 'info' ? 'i' : '✓');
      render(
        '<div class="modal-overlay">' +
          '<div class="modal" role="dialog" aria-modal="true">' +
            '<div class="modal-icon ' + type + '">' + icon + '</div>' +
            '<h3 class="modal-title">' + (opts.title || 'Succes') + '</h3>' +
            '<p class="modal-message">' + (opts.message || '') + '</p>' +
            '<button class="modal-btn" type="button" data-modal-close>OK</button>' +
          '</div>' +
        '</div>'
      );
      return new Promise(function (resolve) {
        var root = document.getElementById('modal-root');
        root.addEventListener('click', function handler(e) {
          if (e.target.matches('[data-modal-close]') || e.target.classList.contains('modal-overlay')) {
            close();
            root.removeEventListener('click', handler);
            resolve();
          }
        });
      });
    },
    confirm: function (opts) {
      opts = opts || {};
      render(
        '<div class="modal-overlay">' +
          '<div class="modal" role="dialog" aria-modal="true">' +
            '<div class="modal-icon warn">?</div>' +
            '<h3 class="modal-title">' + (opts.title || 'Confirmare') + '</h3>' +
            '<p class="modal-message">' + (opts.message || 'Ești sigur?') + '</p>' +
            '<div class="modal-actions">' +
              '<button class="modal-btn ghost" type="button" data-modal-cancel>Anulează</button>' +
              '<button class="modal-btn danger" type="button" data-modal-ok>Confirmă</button>' +
            '</div>' +
          '</div>' +
        '</div>'
      );
      return new Promise(function (resolve) {
        var root = document.getElementById('modal-root');
        function handler(e) {
          if (e.target.matches('[data-modal-ok]')) { close(); root.removeEventListener('click', handler); resolve(true); }
          if (e.target.matches('[data-modal-cancel]') || e.target.classList.contains('modal-overlay')) { close(); root.removeEventListener('click', handler); resolve(false); }
        }
        root.addEventListener('click', handler);
      });
    }
  };
})();