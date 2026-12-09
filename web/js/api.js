// Shared by every page: talking to the Java ApiServer, plus small display helpers.
//
// How a button press reaches the backend:
//   page JS calls api("/api/shop/buy", { itemId: "F001" })
//   -> fetch() sends POST /api/shop/buy with the body "itemId=F001"
//   -> ApiServer.handleApi() calls ShopManager.buy() and replies with JSON
//   -> the promise below resolves to that JSON, e.g. {"ok":true,"message":"...","coins":41}
//      or {"ok":false,"error":"InsufficientCoinsException","message":"..."}
//
// This file (and every page) only shows what the API sends back.
// No XP, coins, levels or rule checks are worked out in JavaScript.

(function () {

  // ---------- requests ----------

  // api(path)          -> GET  (GET routes never have parameters)
  // api(path, params)  -> POST, params sent as a form body (URLSearchParams),
  //                       e.g. api("/api/day/next", {}) for a POST with no parameters.
  // Always resolves to a JSON object with "ok"; it never rejects, so every page
  // handles a dead server the same way it handles a backend exception.
  window.api = function (path, params) {
    var options = { method: "GET" };
    if (params !== undefined) {
      options = {
        method: "POST",
        headers: { "Content-Type": "application/x-www-form-urlencoded; charset=UTF-8" },
        body: new URLSearchParams(params).toString()
      };
    }
    return fetch(path, options)
      .then(function (response) { return response.json(); })
      .catch(function () {
        return { ok: false, error: "NetworkError",
                 message: "Could not reach the StudyPal server. Is the Java program still running?" };
      });
  };

  // ---------- small display helpers ----------

  // Makes text safe to put inside innerHTML (a name like <b> shows as text, not as HTML).
  window.esc = function (s) {
    return String(s).replace(/[&<>"]/g, function (c) {
      return { "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;" }[c];
    });
  };

  // Loading state: disable the button and show a spinner while a request runs.
  window.busy = function (btn, label) {
    btn.dataset.label = btn.innerHTML;
    btn.disabled = true;
    btn.innerHTML = '<span class="spinner" aria-hidden="true"></span>' + label;
  };
  window.idle = function (btn) {
    btn.disabled = false;
    btn.innerHTML = btn.dataset.label;
  };

  // "ExceptionName: message" for a failed reply, ready for a notice.
  window.errorHtml = function (r) {
    return "<b>" + esc(r.error) + ":</b> " + esc(r.message);
  };

  // ---------- companion pictures ----------

  // Each stage is drawn in the same 320x320 box standing on the same floor line,
  // and shown at this scale, so the stages compare at one scale (growth reads as height).
  window.STAGE_SCALE = [0.64, 0.82, 1];

  // Stage names and the level each stage starts at, used only as captions on the
  // evolution strip (FRAMEWORK section 3 and each companion's getStageName()).
  // The real stage always comes from /api/status; JS never decides it.
  window.STAGE_NAMES = {
    CAPYBARA: ["Capy Pup", "Capybara", "Hot Spring King"],
    HIGHLAND: ["Calf", "Highland Cow", "Highland Chief"],
    FROG: ["Froglet", "Toadstool", "Forest Sage"],
    GHOST: ["Wisp", "Boo", "Lantern Spirit"],
    SEAL: ["Mochi Pup", "Mochi Seal", "Moon Mochi"]
  };
  window.STAGE_LEVELS = [1, 5, 10];

  // <img> for one companion stage, e.g. images/frog-1.svg
  window.companionImg = function (species, stage, alt) {
    var file = String(species || "capybara").toLowerCase() + "-" + stage + ".svg";
    return '<img src="images/' + file + '" alt="' + esc(alt || "") + '">';
  };

  // ---------- who may open this page ----------

  // Every page calls guard() first. It asks /api/me who is logged in and sends
  // the visitor to the right page if this one is not for them:
  //   "login"     the login page: logged-in visitors move on
  //   "companion" Create Companion: students who still have no companion
  //   "onboarding" the questions after that: students who have not answered them yet
  //   "student"   Home / Shop / Story / Report: students with a companion
  //   "admin"     Admin page: the admin only
  // Resolves with the /api/me reply when the visitor may stay.
  window.guard = function (page) {
    return api("/api/me").then(function (me) {
      var go = null;
      // the theme follows the account: logged out (login page) = the default theme
      if (window.applyTheme && me.ok) applyTheme(me.loggedIn ? me.theme : "matcha");
      if (!me.ok) {
        go = null;                                   // server error: stay and let the page show it
      } else if (!me.loggedIn) {
        if (page !== "login") go = "index.html";
      } else if (me.role === "ADMIN") {
        if (page !== "admin") go = "admin.html";
      } else if (!me.hasCompanion) {
        if (page !== "companion") go = "companion.html";
      } else if (!me.onboarded) {
        if (page !== "onboarding") go = "onboarding.html";
      } else if (page !== "student") {
        go = "home.html";
      }
      if (go) {
        location.replace(go);
        return new Promise(function () {});          // never resolves: the page is leaving
      }
      return me;
    });
  };

  // Logout link in the top bar: tell the server, then go back to the login page.
  document.addEventListener("click", function (ev) {
    var link = ev.target.closest(".logout");
    if (!link) return;
    ev.preventDefault();
    api("/api/logout", {}).then(function () { location.href = "index.html"; });
  });

})();

// ---------- recovery code card ----------
// Fills a .code-card with a freshly made recovery code (shown only once) and wires its
// Copy button. onSaved (optional) runs when the "I saved it" box is ticked and Continue is pressed.
window.showRecoveryCode = function (card, code, onSaved) {
  card.querySelector(".code-text").textContent = code;
  card.hidden = false;
  var copy = card.querySelector(".copy");
  if (copy) copy.onclick = function () {
    if (navigator.clipboard) navigator.clipboard.writeText(code).then(function () { copy.textContent = "Copied!"; });
  };
  var ack = card.querySelector(".ack input"), go = card.querySelector(".go");
  if (ack && go) {
    go.disabled = true;
    ack.checked = false;
    ack.onchange = function () { go.disabled = !ack.checked; };
    go.onclick = function () { if (onSaved) onSaved(); };
  }
};
