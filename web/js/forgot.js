// Forgot password page: username + the recovery code saved at register (or made in Settings)
// + a new password -> /api/password/recover. The reply has a NEW recovery code (the old one is
// used up), shown once. The backend checks everything (code, wrong-try lock, password rules).
// APIs used: /api/me (through guard: a logged-in visitor is sent on), /api/password/recover

(function () {
  var $ = function (id) { return document.getElementById(id); };

  function notice(id, kind, html) { var n = $(id); n.className = "notice" + (kind ? " " + kind : ""); n.innerHTML = html; n.hidden = false; }
  function clear(id) { $(id).hidden = true; }

  $("rec-form").addEventListener("submit", function (ev) {
    ev.preventDefault();
    clear("notice0");
    // only checks that the two boxes match (a typing check, not a password rule)
    if ($("rec-new1").value !== $("rec-new2").value) {
      notice("notice0", "error", "<b>The two new passwords are different.</b> Type the same one twice."); return;
    }
    var btn = $("rec-btn");
    busy(btn, "Saving…");
    api("/api/password/recover", { account: $("rec-account").value, recoveryCode: $("rec-code").value, newPassword: $("rec-new1").value }).then(function (r) {
      idle(btn);
      if (!r.ok) { notice("notice0", "error", errorHtml(r)); return; }
      $("rec-form").hidden = true;
      $("lead").textContent = r.message;
      showRecoveryCode($("code-card"), r.recoveryCode, function () { location.href = "index.html"; });
    });
  });

  // A logged-in visitor doesn't need this page: guard sends them to their own page.
  guard("login").then(function () { $("rec-account").focus(); });
})();
