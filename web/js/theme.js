// Page theme, loaded in <head> before the page is drawn so it never flashes the wrong colours.
// The student's theme is saved with their account (/api/me sends it); this file only
// remembers the last one in the browser so the first paint already uses it.
// guard() in api.js calls applyTheme() with the real value once /api/me answers.
// The colours themselves are CSS: html[data-theme="..."] blocks in css/style.css.

(function () {
  var KEY = "studypal-theme";

  window.applyTheme = function (theme) {
    document.documentElement.setAttribute("data-theme", theme || "matcha");
    try { localStorage.setItem(KEY, theme || "matcha"); } catch (e) { /* private mode: just skip */ }
  };

  var saved = null;
  try { saved = localStorage.getItem(KEY); } catch (e) { saved = null; }
  document.documentElement.setAttribute("data-theme", saved || "matcha");
})();
