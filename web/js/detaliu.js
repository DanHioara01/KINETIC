/*
 * Pagina de detaliu: antrenamentul se alege după ?id= din URL, iar seturile lui
 * sunt filtrate după `antrenamentUuid` (relația 1-N din bază).
 * `id` vine din exterior, deci orice text afișat trece prin KineticSafe.escape.
 */
(function () {
  var mock = window.KINETIC_MOCK || {};
  var antrenamente = mock.sync_antrenamente || [];
  var exercitii = mock.sync_exercitii || [];
  var esc = window.KineticSafe.escape;

  var fmtNumar = new Intl.NumberFormat('ro-RO');
  var fmtData = new Intl.DateTimeFormat('ro-RO', {
    weekday: 'long', day: 'numeric', month: 'long', year: 'numeric',
    timeZone: 'Europe/Bucharest'
  });
  var fmtOra = new Intl.DateTimeFormat('ro-RO', {
    hour: '2-digit', minute: '2-digit', timeZone: 'Europe/Bucharest'
  });

  function paramId() {
    var p = new URLSearchParams(window.location.search).get('id');
    return p || '';
  }

  /* seturile în ordinea logării, grupate pe exercițiu */
  function grupeaza(uuid) {
    var ordine = [];
    var map = {};
    exercitii
      .filter(function (s) { return s.antrenamentUuid === uuid; })
      .forEach(function (s) {
        if (!map[s.numeExercitiu]) {
          map[s.numeExercitiu] = { nume: s.numeExercitiu, exerciseId: s.exerciseId, sets: [] };
          ordine.push(map[s.numeExercitiu]);
        }
        map[s.numeExercitiu].sets.push(s);
      });
    return ordine;
  }

  function randeazaGol(mesaj) {
    var box = document.getElementById('detaliu');
    box.innerHTML =
      '<div class="empty"><p>' + esc(mesaj) + '</p>' +
      '<button type="button" id="inapoi-jurnal">Înapoi la jurnal</button></div>';
    var btn = document.getElementById('inapoi-jurnal');
    if (btn) btn.addEventListener('click', function () { window.location.href = 'index.html'; });
  }

  function sectiuneExercitiu(g) {
    var total = g.sets.reduce(function (t, s) { return t + (s.greutateKg * s.repetari); }, 0);

    var randuri = g.sets.map(function (s) {
      return (
        '<tr>' +
          '<td>' + s.setIndex + '</td>' +
          '<td class="hl">' + fmtNumar.format(s.greutateKg) + '</td>' +
          '<td>' + s.repetari + '</td>' +
          '<td>' + (s.rpe || '—') + '</td>' +
        '</tr>'
      );
    }).join('');

    return (
      '<section class="exercise">' +
        '<div class="name">' +
          '<h3>' + esc(g.nume) + '</h3>' +
          '<span>' + g.sets.length + ' seturi · ' + fmtNumar.format(total) + ' kg</span>' +
        '</div>' +
        '<table class="sets">' +
          '<thead><tr><th>Set</th><th>Greutate (kg)</th><th>Repetări</th><th>RPE</th></tr></thead>' +
          '<tbody>' + randuri + '</tbody>' +
        '</table>' +
      '</section>'
    );
  }

  function randeaza(a) {
    var seturi = grupeaza(a.uuid);
    var totalSeturi = seturi.reduce(function (t, g) { return t + g.sets.length; }, 0);

    document.getElementById('detaliu').innerHTML =
      '<a class="back" href="index.html">' +
        '<svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" ' +
        'stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><path d="M15 6l-6 6 6 6"/></svg>' +
        'Jurnal' +
      '</a>' +
      '<div class="page-head">' +
        '<div class="eyebrow">Antrenament jurnalizat</div>' +
        '<h1 class="page-title">' + esc(a.grupaMusculara) + '</h1>' +
        '<p class="page-sub">' + fmtData.format(new Date(a.data)) + ' · ' + fmtOra.format(new Date(a.data)) + '</p>' +
      '</div>' +
      '<div class="stats">' +
        '<div class="stat"><span class="eyebrow">Volum total</span>' +
          '<b>' + fmtNumar.format(a.totalWeight) + '<small>kg</small></b></div>' +
        '<div class="stat"><span class="eyebrow">Exerciții</span>' +
          '<b>' + seturi.length + '</b></div>' +
        '<div class="stat"><span class="eyebrow">Seturi</span>' +
          '<b>' + totalSeturi + '</b></div>' +
      '</div>' +
      '<div class="notes-block">' +
        '<span class="eyebrow">Notițe</span>' +
        '<p>' + esc(a.notes) + '</p>' +
      '</div>' +
      '<section class="notes-block" style="margin-top:18px">' +
        '<span class="eyebrow">Recenzii (mock)</span>' +
        '<p>„Antrenament intens, dar bine structurat.” — Andrei</p>' +
        '<p>„Volum bun pentru grupa țintă.” — Maria</p>' +
      '</section>' +
      seturi.map(sectiuneExercitiu).join('');
  }

  function init() {
    window.KineticLayout.mount({ active: 'detaliu' });

    var id = paramId();
    var a = antrenamente.filter(function (x) { return x.uuid === id; })[0];

    if (!a) {
      randeazaGol(id
        ? 'Nu găsesc antrenamentul cu id „' + id + '”.'
        : 'Deschide un antrenament din jurnal pentru a-i vedea detaliile.');
      return;
    }
    randeaza(a);
    document.title = a.grupaMusculara + ' · KINETIC';
  }

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', init);
  } else {
    init();
  }
})();
