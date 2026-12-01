/*
 * Pagina principală (jurnalul): lista se generează din datele din js/data.js,
 * iar filtrele de grupă musculară schimbă doar DOM-ul, fără reîncărcare.
 * Toate valorile care ajung în innerHTML trec prin KineticSafe.escape.
 */
(function () {
  var mock = window.KINETIC_MOCK || {};
  var antrenamente = mock.sync_antrenamente || [];
  var exercitii = mock.sync_exercitii || [];
  var esc = window.KineticSafe.escape;

  var GRUPA_TODATE = 'Toate';
  var grupaActiva = GRUPA_TODATE;

  var fmtNumar = new Intl.NumberFormat('ro-RO');
  var fmtData = new Intl.DateTimeFormat('ro-RO', {
    weekday: 'short', day: '2-digit', month: 'short', year: 'numeric',
    timeZone: 'Europe/Bucharest'
  });
  var fmtOra = new Intl.DateTimeFormat('ro-RO', {
    hour: '2-digit', minute: '2-digit', timeZone: 'Europe/Bucharest'
  });

  var chevron =
    '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" ' +
    'stroke-linecap="round" stroke-linejoin="round"><path d="M9 6l6 6-6 6"/></svg>';

  /* seturile unui antrenament + numărul de exerciții distincte */
  function seturiPentru(uuid) {
    var seturi = exercitii.filter(function (s) { return s.antrenamentUuid === uuid; });
    var nume = [];
    seturi.forEach(function (s) {
      if (nume.indexOf(s.numeExercitiu) === -1) nume.push(s.numeExercitiu);
    });
    return { seturi: seturi, exercitii: nume.length };
  }

  function card(a) {
    var info = seturiPentru(a.uuid);
    return (
      '<article class="card" data-grupa="' + esc(a.grupaMusculara) + '">' +
        '<div class="eyebrow">' + esc(a.grupaMusculara) + '</div>' +
        '<div class="date">' + fmtData.format(new Date(a.data)) + ' · ' + fmtOra.format(new Date(a.data)) + '</div>' +
        '<div class="value">' +
          '<span class="big">' + fmtNumar.format(a.totalWeight) + '</span>' +
          '<span class="unit">kg</span>' +
        '</div>' +
        '<p class="notes">' + esc(a.notes) + '</p>' +
        '<div class="row">' +
          '<span class="meta">' + info.exercitii + ' exerciții · ' + info.seturi.length + ' seturi</span>' +
          '<a class="go" href="antrenament.html?id=' + encodeURIComponent(a.uuid) + '">Detalii ' + chevron + '</a>' +
        '</div>' +
      '</article>'
    );
  }

  /* chip-urile de filtru rezultă din date: Toate + grupele distincte */
  function grupe() {
    var list = [GRUPA_TODATE];
    antrenamente.forEach(function (a) {
      if (list.indexOf(a.grupaMusculara) === -1) list.push(a.grupaMusculara);
    });
    return list;
  }

  function randeazaFiltre() {
    var box = document.getElementById('filtre');
    if (!box) return;
    box.innerHTML = grupe().map(function (g) {
      var activ = g === grupaActiva;
      return (
        '<button class="filter-btn" type="button" data-grupa="' + esc(g) + '" ' +
          'aria-pressed="' + (activ ? 'true' : 'false') + '">' + esc(g) + '</button>'
      );
    }).join('');
  }

  function randeazaLista() {
    var box = document.getElementById('lista');
    if (!box) return;

    var afisate = antrenamente.filter(function (a) {
      return grupaActiva === GRUPA_TODATE || a.grupaMusculara === grupaActiva;
    });

    box.innerHTML = afisate.length
      ? afisate.map(card).join('')
      : '<div class="empty"><p>Niciun antrenament înregistrat pentru „' + esc(grupaActiva) + '”.</p>' +
        '<button type="button" id="reset-filtre">Arată toate</button></div>';

    var count = document.getElementById('numar');
    if (count) count.textContent = afisate.length + ' din ' + antrenamente.length + ' antrenamente';
  }

  function seteazaFiltru(g) {
    grupaActiva = g;
    randeazaFiltre();
    randeazaLista();          /* doar DOM-ul se schimbă — pagina nu se reîncarcă */
  }

  function init() {
    window.KineticLayout.mount({ active: 'jurnal' });

    randeazaFiltre();
    randeazaLista();

    document.addEventListener('click', function (e) {
      var chip = e.target.closest ? e.target.closest('.filter-btn') : null;
      if (chip) { seteazaFiltru(chip.getAttribute('data-grupa')); return; }
      if (e.target && e.target.id === 'reset-filtre') seteazaFiltru(GRUPA_TODATE);
    });
  }

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', init);
  } else {
    init();
  }
})();
