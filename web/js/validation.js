/*
 * Validare client-side pentru formulare (comoditate pentru utilizator).
 * NU ține loc de validarea de pe server: backend-ul validează separat fiecare câmp.
 * Utilizare:
 *   KineticValidate.attach(form, rules)  // rules: { fieldName: { required, email, minLength, match, label } }
 * Returnează true dacă valid.
 */
(function () {
  function showError(input, msg) {
    input.classList.add('is-invalid');
    var err = input.parentElement.querySelector('.field-error');
    if (!err) {
      err = document.createElement('small');
      err.className = 'field-error';
      input.parentElement.appendChild(err);
    }
    err.textContent = msg;
  }
  function clearError(input) {
    input.classList.remove('is-invalid');
    var err = input.parentElement.querySelector('.field-error');
    if (err) err.textContent = '';
  }
  function validateField(input, rule) {
    clearError(input);
    var v = (input.value || '').trim();
    if (rule.required && !v) { showError(input, (rule.label || 'Câmpul') + ' este obligatoriu.'); return false; }
    if (rule.email && v && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(v)) { showError(input, 'E-mail invalid.'); return false; }
    if (rule.minLength && v.length < rule.minLength) { showError(input, 'Minim ' + rule.minLength + ' caractere.'); return false; }
    if (rule.match) {
      var other = document.querySelector(rule.match);
      if (other && v !== other.value.trim()) { showError(input, 'Valorile nu coincid.'); return false; }
    }
    if (rule.pattern && v && !rule.pattern.test(v)) { showError(input, rule.patternMsg || 'Format invalid.'); return false; }
    return true;
  }
  function attach(form, rules) {
    if (!form) return true;
    var ok = true;
    Object.keys(rules).forEach(function (name) {
      var input = form.querySelector('[name="' + name + '"], #' + name);
      if (!input) return;
      if (!validateField(input, rules[name])) ok = false;
      input.addEventListener('input', function () { validateField(input, rules[name]); });
    });
    return ok;
  }
  window.KineticValidate = { attach: attach, validateField: validateField };
})();