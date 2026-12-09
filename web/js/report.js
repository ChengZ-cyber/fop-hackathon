// Weekly Reports page: one report per game week (Week 1 = Day 1-7, Week 2 = Day 8-14, ...).
// The left column lists every week as a row with its total minutes as a bar; click a row
// to open that week's saved report on the paper. The button writes or updates the open
// week's report: the backend decides when that is allowed (this week once a day, a finished
// week once) and sends canGenerate; the page only shows what it sends.
// APIs used: /api/reports (all weeks), /api/report/weekly (write one), /api/status (coins, companion).
(function () {
  var $ = function (id) { return document.getElementById(id); };
  var status = null, printed = false;
  var weeks = [], openWeek = 0;   // the /api/reports weeks (newest first) and the week on the paper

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
    // Same rule as the Shop page: the bubble never covers other content. If it would
    // come within 8px of the subject bars above the companion, it stays hidden.
    var bars = document.querySelector(".subjects.in-stage");
    if (!bars.hidden && bubble.getBoundingClientRect().top < bars.getBoundingClientRect().bottom + 8) bubble.hidden = true;
  }

  // This week's minutes per subject as bars. The backend sends them already
  // sorted, most minutes first; each bar's length is its minutes compared with
  // the longest subject (a drawing scale only, no game rule).
  // The page has two copies of the bars: above the companion on wide screens, and
  // under the Print button on narrow ones (CSS shows one of them).
  var MAX_BARS = 5;       // the rest are listed in the report text itself
  var lastSubjects = null;

  // Draws up to `rows` subjects into one copy. animate = grow the bars from 0.
  function drawBars(box, list, rows, animate) {
    var ol = box.querySelector(".bars"), more = box.querySelector(".bars-more");
    var html = "", moreText = "";
    if (!list.length) {
      html = '<li class="none">No study logged this week yet.</li>';
    } else {
      var most = 0, shown = Math.min(rows, list.length);
      for (var i = 0; i < list.length; i++) most = Math.max(most, list[i].minutes);
      for (i = 0; i < shown; i++) {
        var pct = most > 0 ? list[i].minutes / most * 100 : 0;
        html += '<li><span class="name">' + esc(list[i].name) + '</span>' +
          '<span class="min">' + list[i].minutes + ' min</span>' +
          '<span class="gauge" aria-hidden="true"><i style="--w:' + pct + '%;--d:' + (i * 90) + 'ms"></i></span></li>';
      }
      var rest = list.length - shown;
      if (rest > 0) moreText = "+ " + rest + " more subject" + (rest > 1 ? "s" : "") + " in the report";
    }
    ol.innerHTML = html;
    more.textContent = moreText; more.hidden = !moreText;
    box.hidden = false;
    ol.classList.remove("drawn");
    if (animate) void ol.offsetWidth;   // start every bar at 0, then let CSS grow it
    ol.classList.add("drawn");
  }

  // The copy above the companion drops rows until it clears the companion's head
  // by 8px (a big Cat King or Great Dragon leaves less room on short screens).
  function fitStageBars(animate) {
    var box = document.querySelector(".subjects.in-stage"), stage = document.querySelector(".stage");
    if (!lastSubjects) return;
    var rows = MAX_BARS;
    drawBars(box, lastSubjects, rows, animate);
    if (getComputedStyle(stage).display === "none") return;
    var headTop = $("pet").getBoundingClientRect().top;
    while (rows > 1 && box.getBoundingClientRect().bottom > headTop - 8) {
      rows--;
      drawBars(box, lastSubjects, rows, animate);
    }
  }

  function renderSubjects(list) {
    if (!list) { hideSubjects(); return; }              // a server without the "subjects" field
    lastSubjects = list;
    drawBars(document.querySelector(".subjects.in-intro"), list, MAX_BARS, true);
    fitStageBars(true);
  }
  function hideSubjects() {
    var boxes = document.querySelectorAll(".subjects");
    for (var b = 0; b < boxes.length; b++) boxes[b].hidden = true;
  }

  // ---------- the week rows ----------
  function weekObj(n) { for (var i = 0; i < weeks.length; i++) if (weeks[i].week === n) return weeks[i]; return null; }

  function drawWeeks() {
    var most = 0, html = "";
    weeks.forEach(function (w) { most = Math.max(most, w.minutes); });
    weeks.forEach(function (w) {
      var pct = most > 0 ? w.minutes / most * 100 : 0;
      var current = w === weeks[0];
      var state = w.hasReport ? '<span class="ok">report \u2713 Day ' + w.updatedDay + "</span>" : "no report yet";
      html += '<li><button class="week" type="button" data-week="' + w.week + '"' + (w.week === openWeek ? ' aria-current="true"' : "") + ">" +
        "<b>Week " + w.week + '</b><span class="m">' + w.minutes + " min</span>" +
        '<span class="bar" aria-hidden="true"><i style="--w:' + pct + '%"></i></span>' +
        "<small>Day " + w.fromDay + "\u2013" + w.toDay + (current ? " \u00b7 this week" : "") + " \u00b7 " + state + "</small></button></li>";
    });
    $("weeks").innerHTML = html;
  }

  $("weeks").addEventListener("click", function (ev) {
    var b = ev.target.closest("button.week");
    if (!b) return;
    openWeekOnPaper(parseInt(b.dataset.week, 10), true);
  });

  // The button says what it will do for the open week (all from the API's canGenerate).
  function drawButton() {
    var w = weekObj(openWeek), btn = $("print");
    if (!w) return;
    btn.classList.toggle("done", !w.canGenerate);
    btn.disabled = !w.canGenerate;
    if (w.canGenerate) btn.textContent = (w.hasReport ? "Update" : "Write") + " Week " + w.week + " report";
    else btn.textContent = w === weeks[0] ? "Updated today \u2713" : "Week " + w.week + " is saved";
  }

  // Puts the open week's saved report on the paper (or the empty stub if it has none).
  function openWeekOnPaper(n, animate) {
    var w = weekObj(n);
    if (!w) return;
    openWeek = n;
    history.replaceState(null, "", "#week-" + n);
    $("notice").hidden = true;
    drawWeeks(); drawButton();
    var titles = document.querySelectorAll(".subjects-title");
    for (var i = 0; i < titles.length; i++) titles[i].textContent = "Week " + n + " by subject";
    renderSubjects(w.subjects);
    var strip = $("strip");
    if (!w.hasReport) {
      strip.hidden = true; $("stub").hidden = false;
      $("stub-text").textContent = "No report for Week " + n + " yet";
      printed = false;
      return;
    }
    $("report-text").textContent = w.reportText;
    $("report-text").scrollTop = 0;
    $("stamp").textContent = "Week " + n + " \u00b7 Day " + w.fromDay + "\u2013" + w.toDay + " \u00b7 updated Day " + w.updatedDay;
    $("offline").hidden = w.aiAvailable;
    $("stub").hidden = true;
    strip.hidden = false;
    printed = true;
    if (animate) { strip.classList.remove("pulling", "feeding"); void strip.offsetWidth; strip.classList.add("feeding"); }
    updateCue();
  }

  // A freshly written report: swap it into the week list and feed it down from the lintel.
  function show(r) {
    for (var i = 0; i < weeks.length; i++) if (weeks[i].week === r.week.week) weeks[i] = r.week;
    openWeekOnPaper(r.week.week, true);
    var pet = $("pet"); pet.classList.remove("hop"); void pet.offsetWidth; pet.classList.add("hop");
    setTimeout(function () { say(r.aiAvailable === false ? "No AI today, so these are simple tips." : "Fresh off the press. Read the advice!"); }, 900);
    // When the feed finishes, roll the paper on to the end so the advice is in view.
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
    var btn = this, strip = $("strip"), week = openWeek;
    $("notice").hidden = true; say("");
    busy(btn, "Printing\u2026");
    // Pull the old printout back in first. The new report is only shown once
    // both the pull has finished and the backend has answered, in either order.
    var pulled = new Promise(function (done) {
      if (!printed) return done();
      strip.classList.remove("feeding"); strip.classList.add("pulling");
      setTimeout(done, 350);
    }).then(function () {
      strip.hidden = true; $("stub").hidden = false; $("stub").classList.add("working");
      $("stub-text").textContent = "Printing Week " + week + "\u2026";
    });
    Promise.all([api("/api/report/weekly", { week: week }), api("/api/status"), pulled]).then(function (res) {
      var r = res[0];
      $("stub").classList.remove("working");
      idle(btn);
      if (res[1].ok) { status = res[1]; $("coins").textContent = status.coins; }
      if (!r.ok) { openWeekOnPaper(week, false); notice("error", errorHtml(r)); return; }
      show(r);
    });
  });

  // Coins pill and the companion come from /api/status; the weeks from /api/reports.
  guard("student").then(function () {
    return Promise.all([api("/api/status"), api("/api/reports")]);
  }).then(function (res) {
    var st = res[0], rep = res[1];
    if (!st.ok) { notice("error", errorHtml(st)); return; }
    if (!rep.ok) { notice("error", errorHtml(rep)); return; }
    status = st;
    $("coins").textContent = st.coins;
    $("lead-name").textContent = st.companion.name;
    $("pet").innerHTML = companionImg(st.companion.species, st.companion.stage, st.companion.name + " the " + st.companion.stageName);
    $("pet").style.setProperty("--s", STAGE_SCALE[st.companion.stage]);
    weeks = rep.weeks;
    // how far the next week is: the game moves one day each time Next Day is pressed on Home
    var n = rep.daysToNextWeek;
    $("next-week").innerHTML = "Week " + (rep.currentWeek + 1) + " starts in <b>" + n + (n === 1 ? " day" : " days") +
      '</b>. Press <a href="home.html">Next Day on Home</a> to move on.';
    $("next-week").hidden = false;
    var asked = parseInt((location.hash.match(/week-(\d+)/) || [])[1], 10);
    openWeekOnPaper(weekObj(asked) ? asked : rep.currentWeek, false);
    if (!printed) say("Press the button and I'll sum up Week " + openWeek + ".");
  });
  // Re-place the speech bubble when the window changes size (e.g. full screen on a projector).
  var resizeTimer = 0;
  window.addEventListener("resize", function () {
    clearTimeout(resizeTimer);
    resizeTimer = setTimeout(function () {
      // refit the bars to the new room above the companion (no grow animation), then the bubble
      if (!document.querySelector(".subjects.in-stage").hidden) fitStageBars(false);
      if (lastSaid) say(lastSaid);
    }, 120);
  });
})();
