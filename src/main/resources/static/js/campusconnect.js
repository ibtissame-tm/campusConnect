/* CampusConnect — comportements d'interface
   Emplacement : src/main/resources/static/js/campusconnect.js
   Aucune dépendance. Tous les formulaires restent de vrais <form> Spring MVC (POST + CSRF) :
   ce script ne fait qu'améliorer l'expérience (menu mobile, modales, onglets, mot de passe). */
(function () {
  'use strict';
  var $ = function (s, r) { return (r || document).querySelector(s); };
  var $$ = function (s, r) { return Array.prototype.slice.call((r || document).querySelectorAll(s)); };

  /* --- Menu mobile --- */
  var sidebar = $('#sidebar'), overlay = $('#overlay'), toggle = $('#menuToggle');
  function setMenu(open) {
    if (!sidebar) return;
    sidebar.classList.toggle('open', open);
    if (overlay) overlay.classList.toggle('show', open);
  }
  if (toggle) toggle.addEventListener('click', function () { setMenu(!sidebar.classList.contains('open')); });
  if (overlay) overlay.addEventListener('click', function () { setMenu(false); });

  /* --- Modales : <button data-open-modal="id"> ouvre #id --- */
  function closeModals() { $$('.modal.open').forEach(function (m) { m.classList.remove('open'); }); }
  $$('[data-open-modal]').forEach(function (b) {
    b.addEventListener('click', function () {
      var m = document.getElementById(b.getAttribute('data-open-modal'));
      if (m) m.classList.add('open');
    });
  });
  $$('.modal').forEach(function (m) {
    $$('[data-close-modal]', m).forEach(function (b) { b.addEventListener('click', function () { m.classList.remove('open'); }); });
    m.addEventListener('click', function (e) { if (e.target === m) m.classList.remove('open'); });
  });
  document.addEventListener('keydown', function (e) { if (e.key === 'Escape') { setMenu(false); closeModals(); } });

  /* --- Onglets : <button data-tab="x" data-tab-group="g"> + <div class="tab-panel" data-panel="x" data-tab-group="g"> --- */
  function openTab(btn) {
    var g = btn.getAttribute('data-tab-group'), name = btn.getAttribute('data-tab');
    $$('[data-tab][data-tab-group="' + g + '"]').forEach(function (b) { b.classList.toggle('active', b === btn); });
    $$('.tab-panel[data-tab-group="' + g + '"]').forEach(function (p) { p.classList.toggle('active', p.getAttribute('data-panel') === name); });
  }
  $$('[data-tab]').forEach(function (btn) {
    btn.addEventListener('click', function () {
      openTab(btn);
      if (history.replaceState) history.replaceState(null, '', '#' + btn.getAttribute('data-tab'));
    });
  });
  /* Après une redirection (ex. /admin#roles), on rouvre l'onglet concerné. */
  if (location.hash) {
    var cible = $('[data-tab="' + location.hash.substring(1) + '"]');
    if (cible) openTab(cible);
  }

  /* --- Confirmation des actions destructives : <form data-confirm-msg="..."> --- */
  $$('form[data-confirm-msg]').forEach(function (f) {
    f.addEventListener('submit', function (e) {
      if (!window.confirm(f.getAttribute('data-confirm-msg'))) e.preventDefault();
    });
  });

  /* --- Mot de passe : jauge de robustesse + confirmation --- */
  var pw = $('input[data-strength]'), bar = $('.strength i'), confirmInput = $('input[data-confirm]');
  if (pw && bar) pw.addEventListener('input', function () {
    var v = pw.value, s = 0;
    if (v.length >= 8) s++;
    if (/[A-Z]/.test(v)) s++;
    if (/[0-9]/.test(v)) s++;
    if (/[^A-Za-z0-9]/.test(v)) s++;
    bar.style.width = (s * 25) + '%';
    bar.style.background = s <= 1 ? 'var(--danger)' : s === 2 ? 'var(--warning)' : s === 3 ? 'var(--blue-600)' : 'var(--success)';
  });
  if (pw && confirmInput) {
    var check = function () {
      confirmInput.setCustomValidity(confirmInput.value && confirmInput.value !== pw.value ? 'Les mots de passe ne correspondent pas' : '');
    };
    pw.addEventListener('input', check);
    confirmInput.addEventListener('input', check);
  }
})();
