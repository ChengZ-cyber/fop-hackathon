// Settings page: theme, study goals, companion name, password.
// Each panel sends its own request; every rule (target range, name length, password rules,
// the theme names) is checked by the backend, and its message is shown in that panel.
// APIs used: /api/me (through guard: the current theme), /api/status (coins, name, goals, recovery),
//            /api/settings/theme, /api/settings/goals, /api/settings/rename, /api/settings/recovery,
//            /api/settings/password

(function () {
  var $ = function (id) { return document.getElementById(id); };

  // The five themes (ids match Student.THEMES and the [data-theme] blocks in style.css)
  var THEMES = [
    ["matcha", "Matcha"], ["midnight", "Midnight"], ["oak", "Oak Wood"], ["night", "Night Study"], ["sakura", "Sakura"]
  ];

  function notice(id, kind, html) { var n = $(id); n.className = "notice" + (kind ? " " + kind : ""); n.innerHTML = html; n.hidden = false; }
  function clear(id) { $(id).hidden = true; }

  // ---------- theme ----------
  // Each card carries its own data-theme, so it is drawn in that theme's colours.
  function drawThemes(current) {
    var html = '<legend class="sr">Theme</legend>';
    THEMES.forEach(function (t) {
      html += '<label class="theme" data-theme="' + t[0] + '"><input type="radio" name="theme" value="' + t[0] + '"' +
        (t[0] === current ? " checked" : "") + '><span class="scene" aria-hidden="true"><span class="jamb"></span>' +
        '<span class="pill"></span><span class="line"></span><span class="floorline"></span></span>' +
        '<span class="name">' + t[1] + '<span class="dot" aria-hidden="true"></span></span></label>';
    });
    $("themes").innerHTML = html;
  }

  var savedTheme = "matcha", saving = false;
  $("themes").addEventListener("change", function (ev) {
    var theme = ev.target.value;
    applyTheme(theme);                      // try it on right away
    if (saving) return;
    saving = true; clear("n-theme");
    api("/api/settings/theme", { theme: theme }).then(function (r) {
      saving = false;
      if (!r.ok) {                          // put the saved one back
        applyTheme(savedTheme); drawThemes(savedTheme);
        notice("n-theme", "error", errorHtml(r)); return;
      }
      savedTheme = theme;
      notice("n-theme", "", esc(r.message));
    });
  });

  // ---------- one form = one request ----------
  function send(formId, btnId, noticeId, label, path, body, after) {
    clear(noticeId);
    var btn = $(btnId);
    busy(btn, label);
    api(path, body).then(function (r) {
      idle(btn);
      if (!r.ok) { notice(noticeId, "error", errorHtml(r)); return; }
      notice(noticeId, "", esc(r.message));
      if (after) after(r);
    });
  }

  $("f-goals").addEventListener("submit", function (ev) {
    ev.preventDefault();
    send("f-goals", "b-goals", "n-goals", "Saving…", "/api/settings/goals", {
      dailyTarget: $("g-target").value.trim(), studyLevel: $("g-level").value, examInDays: $("g-exam").value.trim()
    });
  });

  $("f-name").addEventListener("submit", function (ev) {
    ev.preventDefault();
    send("f-name", "b-name", "n-name", "Saving…", "/api/settings/rename", { name: $("c-name").value });
  });

  $("f-rec").addEventListener("submit", function (ev) {
    ev.preventDefault();
    $("code-card").hidden = true;
    send("f-rec", "b-rec", "n-rec", "Making…", "/api/settings/recovery", { password: $("r-pass").value },
      function (r) {
        $("r-pass").value = "";
        showRecoveryCode($("code-card"), r.recoveryCode);
        $("rec-now").textContent = "Lets you set a new password if you forget it. Making a new one stops the old one working.";
      });
  });

  $("f-pass").addEventListener("submit", function (ev) {
    ev.preventDefault();
    // only checks that the two new boxes match (a typing check, not a password rule)
    if ($("p-new").value !== $("p-again").value) {
      notice("n-pass", "error", "<b>The two new passwords are different.</b> Type the same one twice."); return;
    }
    send("f-pass", "b-pass", "n-pass", "Changing…", "/api/settings/password",
      { oldPassword: $("p-old").value, newPassword: $("p-new").value },
      function () { $("p-old").value = ""; $("p-new").value = ""; $("p-again").value = ""; });
  });

  // ---------- load ----------
  guard("student").then(function (me) {
    savedTheme = me.theme || "matcha";
    drawThemes(savedTheme);
    return api("/api/status");
  }).then(function (st) {
    if (!st.ok) { notice("n-goals", "error", errorHtml(st)); return; }
    $("coins").textContent = st.coins;
    $("c-name").value = st.companion.name;
    $("g-target").value = st.dailyTarget > 0 ? st.dailyTarget : "";
    $("g-level").value = st.studyLevel || "";
    $("g-exam").value = st.examInDays > 0 ? st.examInDays : "";
    if (!st.hasRecoveryCode) $("rec-now").innerHTML = "<b>You don't have a recovery code yet.</b> Make one now so a forgotten password is never a dead end.";
  });
})();
