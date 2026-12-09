// Login / Register page.
// Log in sends the username and password to /api/login; the reply's role and
// hasCompanion decide where to go next. Register creates the account with
// /api/register and then logs straight in. The backend checks everything:
// wrong passwords (AuthException) and bad input (InvalidInputException) come back
// as an error and are shown as "ExceptionName: message".
// Register shows a one-time recovery code (for a forgotten password) before logging in.
// APIs used: /api/me (through guard), /api/login, /api/register

(function () {
  var $ = function (id) { return document.getElementById(id); };
  var mode = "login";   // "login" or "register": which tab is open

  function notice(kind, html) {
    var n = $("notice"); n.className = "notice" + (kind ? " " + kind : ""); n.innerHTML = html; n.hidden = false;
  }
  function clearNotice() { $("notice").hidden = true; }

  // ---------- tabs ----------
  function selectTab(which, focus) {
    var reg = which === "register";
    mode = which;
    $("tab-login").setAttribute("aria-selected", !reg); $("tab-register").setAttribute("aria-selected", reg);
    $("tab-login").tabIndex = reg ? -1 : 0; $("tab-register").tabIndex = reg ? 0 : -1;
    $("panel").setAttribute("aria-labelledby", reg ? "tab-register" : "tab-login");
    $("submit").textContent = reg ? "Create account" : "Log in";
    $("password").setAttribute("autocomplete", reg ? "new-password" : "current-password");
    $("forgot-row").hidden = reg;        // "Forgot password?" only on Log in
    clearNotice();
    if (focus) $(reg ? "tab-register" : "tab-login").focus();
  }
  $("tab-login").addEventListener("click", function () { selectTab("login"); });
  $("tab-register").addEventListener("click", function () { selectTab("register"); });
  document.querySelector(".tabs").addEventListener("keydown", function (ev) {
    if (ev.key === "ArrowRight" || ev.key === "ArrowLeft") {
      selectTab(mode === "login" ? "register" : "login", true); ev.preventDefault();
    }
  });

  // Where each kind of user goes after logging in (same rules as guard() in api.js).
  function nextPage(r) {
    if (r.role === "ADMIN") return "admin.html";
    if (!r.hasCompanion) return "companion.html";
    return r.onboarded ? "home.html" : "onboarding.html";
  }

  // The day-one mark draws itself in again and both companions hop, then the page leaves.
  function welcome(r) {
    var mark = $("mark"), pets = $("pets");
    mark.classList.remove("again"); void mark.offsetWidth; mark.classList.add("again");
    pets.classList.remove("hop"); void pets.offsetWidth; pets.classList.add("hop");
    var quick = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
    setTimeout(function () { location.href = nextPage(r); }, quick ? 0 : 900);
  }

  function logIn(username, password) {
    return api("/api/login", { username: username, password: password });
  }

  // ---------- submit ----------
  $("panel").addEventListener("submit", function (ev) {
    ev.preventDefault();
    var btn = $("submit"), username = $("username").value, password = $("password").value;
    clearNotice();

    if (mode === "login") {
      busy(btn, "Logging in…");
      logIn(username, password).then(function (r) {
        if (!r.ok) { idle(btn); notice("error", errorHtml(r)); return; }
        btn.innerHTML = "Welcome back";
        welcome(r);
      });
      return;
    }

    // Register, show the recovery code once, then log in with the same details.
    busy(btn, "Creating account…");
    api("/api/register", { username: username, password: password }).then(function (r) {
      if (!r.ok) { idle(btn); notice("error", errorHtml(r)); return; }
      $("panel").hidden = true; document.querySelector(".tabs").hidden = true;
      showRecoveryCode($("code-card"), r.recoveryCode, function () { continueIn(r); });
      $("code-card").querySelector(".copy").focus();
    });
  });

  // After the recovery code was saved: log in and go on.
  function continueIn(r) {
    var btn = $("code-card").querySelector(".go"), username = $("username").value, password = $("password").value;
    busy(btn, "Logging in…");
    logIn(username, password).then(function (r2) {
      if (!r2.ok) {
        // the account exists, but the automatic log in failed: let them log in by hand
        idle(btn); $("code-card").hidden = true; $("panel").hidden = false; document.querySelector(".tabs").hidden = false;
        idle($("submit")); selectTab("login");
        notice("", esc(r.message) + "<br>" + errorHtml(r2));
        return;
      }
      btn.innerHTML = "Welcome";
      welcome(r2);
    });
  }

  // Already logged in? guard() sends the visitor to their page instead.
  guard("login").then(function () { $("username").focus(); });
})();
