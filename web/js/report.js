// Weekly Report page: one button asks the backend to write this week's report.
// The text is shown exactly as the backend wrote it (newlines and spacing kept),
// together with where the .txt file was saved. No numbers are worked out here.
// APIs used: /api/report/weekly, /api/status (coins pill, companion, "Printed on Day N").
// Note: aiAvailable is not in the report reply yet (FRAMEWORK section 13, still open).
// The offline label only shows if the backend sends "aiAvailable":false.

(function () {
  var $ = function (id) { return document.getElementById(id); };
  var status = null, printed = false;

  function notice(kind, html) { var n = $("notice"); n.className = "notice" + (kind ? " " + kind : ""); n.innerHTML = html; n.hidden = false; }

  var lastSaid = "";   // what the companion last said, so a resize can re-place it
  function say(text) {
    var bubble = $("bubble"), pet = $("pet"), stage = document.querySelector(".stage");
    lastSaid = text;
    if (!text) { bubble.hidden = true; return; }
    if (!status || getComputedStyle(stage).display === "none") return;
    bubble.textContent = text; bubble.hidden = false;
    var w = pet.offsetWidth, s = STAGE_SCALE[status.companion.stage];
    var left = pet.offsetLeft + w * 0.5 - 40;
    bubble.style.left = Math.max(8, Math.min(left, stage.clientWidth - bubble.offsetWidth - 8)) + "px";
    bubble.style.bottom = (stage.clientHeight - pet.offsetTop - pet.offsetHeight + w * s * 0.92 + 14) + "px";
  }

  // Lay the new report on the strip and feed it down from the lintel.
  function show(r) {
    var strip = $("strip");
    $("report-text").textContent = r.reportText;
    $("report-text").scrollTop = 0;
    $("stamp").textContent = "Printed on Day " + status.day;
    $("offline").hidden = r.aiAvailable !== false;
    $("path").textContent = r.filePath;
    $("saved").hidden = false;
    $("stub").hidden = true;
    strip.hidden = false;
    strip.classList.remove("pulling", "feeding"); void strip.offsetWidth; strip.classList.add("feeding");
    $("print").innerHTML = "Print again";
    printed = true;
    var pet = $("pet"); pet.classList.remove("hop"); void pet.offsetWidth; pet.classList.add("hop");
    setTimeout(function () { say(r.aiAvailable === false ? "No AI today, so the advice is a simple tip." : "Fresh off the press. Read the advice!"); }, 900);
    // When the feed finishes, roll the paper on to the end so the advice is in view.
    updateCue();
    setTimeout(function () {
      var t = $("report-text");
      if (t.scrollHeight > t.clientHeight) t.scrollTo({ top: t.scrollHeight, behavior: "smooth" });
    }, 1700);
  }

  // Fade the bottom of the strip while there is still text below.
  function updateCue() {
    var t = $("report-text");
    $("strip").classList.toggle("more", t.scrollTop + t.clientHeight < t.scrollHeight - 4);
  }
  $("report-text").addEventListener("scroll", updateCue);

  $("print").addEventListener("click", function () {
    var btn = this, strip = $("strip");
    $("notice").hidden = true; say("");
    busy(btn, "Printing…");
    // Pull the old printout back in first. The new report is only shown once
    // both the pull has finished and the backend has answered, in either order.
    var pulled = new Promise(function (done) {
      if (!printed) return done();
      strip.classList.remove("feeding"); strip.classList.add("pulling");
      setTimeout(done, 350);
    }).then(function () {
      strip.hidden = true; $("stub").hidden = false; $("stub").classList.add("working");
    });
    Promise.all([api("/api/report/weekly", {}), api("/api/status"), pulled]).then(function (res) {
      var r = res[0];
      $("stub").classList.remove("working");
      idle(btn);
      if (res[1].ok) status = res[1];
      if (!r.ok) { notice("error", errorHtml(r)); printed = false; return; }
      show(r);
    });
  });

  // Coins pill and the companion come from /api/status.
  guard("student").then(function () { return api("/api/status"); }).then(function (st) {
    if (!st.ok) { notice("error", errorHtml(st)); return; }
    status = st;
    $("coins").textContent = st.coins;
    $("lead-name").textContent = st.companion.name;
    $("pet").innerHTML = companionImg(st.companion.species, st.companion.stage, st.companion.name + " the " + st.companion.stageName);
    $("pet").style.setProperty("--s", STAGE_SCALE[st.companion.stage]);
    if (!printed) say("Press Print and I'll sum up your week.");
  });
  // Re-place the speech bubble when the window changes size (e.g. full screen on a projector).
  var resizeTimer = 0;
  window.addEventListener("resize", function () {
    clearTimeout(resizeTimer);
    resizeTimer = setTimeout(function () { if (lastSaid) say(lastSaid); }, 120);
  });
})();
