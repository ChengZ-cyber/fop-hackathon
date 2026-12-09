// Study timer on the Home page (feature F1).
// Owner: Jianbao. Task: docs/phase3-jianbao.md (B2). Hooks: docs/phase3-plan.md section 5.
// Draw the timer inside #timer-slot. When it stops, call homeHooks.openConfirm({ minutes: N }).
// Only edit this file and css/timer.css; home.html and home.js belong to Cheng.
//
// How it works in short:
//  - Start saves the start time in localStorage, so a page refresh does not lose the timer.
//  - The screen is redrawn every second, but the time shown is always worked out from
//    (now - start time), never added up second by second.
//  - Stop & log hands the minutes to the existing confirm form. This file never calls an API
//    and never checks any limit: the backend does that and home.js shows the error.

(function () {
  var MINUTE_MS = 60000;            // milliseconds in one minute
  var slot = document.getElementById("timer-slot");

  var key = "";                     // localStorage key, built from the username
  var startTime = 0;                // when the timer started (ms since 1970); 0 = not running
  var ticker = null;                // id of the 1-second setInterval; null = not running
  var savedTitle = "";              // the page title to put back when the timer stops
  var ready = false;                // true after the first "studypal:status" event
  var el = {};                      // the elements we draw, filled in by build()

  // ---------- small helpers ----------

  // Turns a number into two digits: 5 -> "05".
  function pad(n) { return n < 10 ? "0" + n : String(n); }

  // Turns milliseconds into "mm:ss", or "h:mm:ss" once it passes one hour.
  function formatTime(ms) {
    var total = Math.floor(ms / 1000);
    var h = Math.floor(total / 3600);
    var m = Math.floor((total % 3600) / 60);
    var s = total % 60;
    return h > 0 ? h + ":" + pad(m) + ":" + pad(s) : pad(m) + ":" + pad(s);
  }

  // How long the timer has been running. Date.now() is the browser clock in milliseconds.
  function elapsed() { return Math.max(0, Date.now() - startTime); }

  // ---------- saving the start time ----------
  // localStorage is a small store inside the browser that keeps text after a refresh.
  // It can be blocked (for example in some private windows), so every use is in try/catch.

  // Reads the saved start time; returns 0 when nothing valid is saved.
  function loadStart() {
    try {
      var value = Number(localStorage.getItem(key));
      return isFinite(value) && value > 0 ? value : 0;
    } catch (e) { return 0; }
  }

  // Saves the start time.
  function saveStart(time) {
    try { localStorage.setItem(key, String(time)); } catch (e) { /* timer still works until refresh */ }
  }

  // Deletes the saved start time.
  function clearStart() {
    try { localStorage.removeItem(key); } catch (e) { /* nothing to do */ }
  }

  // ---------- drawing ----------

  // Builds the timer once: an idle part, a running part and a small notice.
  function build() {
    slot.innerHTML =
      '<div class="timer">' +
        '<div class="timer-idle">' +
          '<button class="btn secondary" id="timer-start" type="button">Start timer</button>' +
          '<span class="timer-left" id="timer-left"></span>' +
        '</div>' +
        '<div class="timer-run" hidden>' +
          '<div class="timer-time" id="timer-time" role="timer" aria-label="Study time"></div>' +
          '<div class="timer-actions">' +
            '<button class="btn" id="timer-stop" type="button">Stop &amp; log</button>' +
            '<button class="btn quiet" id="timer-cancel" type="button">Cancel</button>' +
          '</div>' +
        '</div>' +
        '<p class="notice timer-note" id="timer-note" role="status" hidden></p>' +
      '</div>';
    el.idle = slot.querySelector(".timer-idle");
    el.run = slot.querySelector(".timer-run");
    el.left = document.getElementById("timer-left");
    el.time = document.getElementById("timer-time");
    el.note = document.getElementById("timer-note");
    document.getElementById("timer-start").addEventListener("click", onStart);
    document.getElementById("timer-stop").addEventListener("click", onStop);
    document.getElementById("timer-cancel").addEventListener("click", onCancel);
  }

  // Shows how far the daily target is ("{N} min to your target"). The numbers come from /api/status.
  function updateLeft(st) {
    st = st || window.homeHooks.getStatus();
    if (!st) return;
    if (!st.dailyTarget) el.left.textContent = "";
    else el.left.textContent = st.targetReached ? "Keep going if you like" : st.targetLeft + " min to your target";
  }

  // Shows or hides the short message under the timer.
  function setNote(text) {
    el.note.textContent = text || "";
    el.note.hidden = !text;
  }

  // Redraws the running time and the browser tab title. Runs once per second.
  function tick() {
    var ms = elapsed();
    var text = formatTime(ms);
    // wrap each colon so CSS can make it blink
    el.time.innerHTML = text.split(":").join('<span class="timer-colon">:</span>');
    document.title = text + " \u00b7 StudyPal";
    if (!el.note.hidden && ms >= MINUTE_MS) setNote("");   // the "1 minute" message is no longer true
  }

  // Switches the screen to "not running" and puts the old tab title back.
  function showIdle() {
    if (ticker !== null) { clearInterval(ticker); ticker = null; }
    if (savedTitle) { document.title = savedTitle; savedTitle = ""; }
    el.run.hidden = true;
    el.idle.hidden = false;
    updateLeft();
  }

  // Switches the screen to "running". setInterval calls tick() again every 1000 ms.
  function showRunning() {
    if (ticker === null) {
      savedTitle = document.title;
      ticker = setInterval(tick, 1000);
    }
    el.idle.hidden = true;
    el.run.hidden = false;
    tick();
  }

  // ---------- button actions ----------

  // Start: remember the start time (also in localStorage) and begin counting.
  function onStart() {
    startTime = Date.now();
    saveStart(startTime);
    setNote("");
    showRunning();
  }

  // Stop & log: under 1 minute keeps running; otherwise hand the minutes to the confirm form.
  function onStop() {
    var minutes = Math.floor(elapsed() / MINUTE_MS);
    if (minutes < 1) {
      setNote("Study for at least 1 minute before logging.");
      return;
    }
    clearStart();
    startTime = 0;
    setNote("");
    showIdle();
    // home.js opens the confirm form; logging, loading and errors are handled there
    window.homeHooks.openConfirm({ minutes: minutes });
  }

  // Cancel: throw the timer away without logging anything.
  function onCancel() {
    clearStart();
    startTime = 0;
    setNote("");
    showIdle();
  }

  // ---------- start-up ----------

  // Runs once, on the first "studypal:status" event. homeHooks.username is "" before this
  // event, so reading it any earlier would give the wrong localStorage key.
  function init(st) {
    if (!slot || !window.homeHooks || !window.homeHooks.username) return;
    key = "studypal-timer-" + window.homeHooks.username;
    build();
    updateLeft(st);
    startTime = loadStart();          // a saved start time means the timer was running before the refresh
    if (startTime > 0) showRunning(); else showIdle();
    ready = true;
  }

  // Every time home.js draws the status: the first one starts us, later ones refresh the minutes left.
  document.addEventListener("studypal:status", function (ev) {
    if (!ready) init(ev.detail.status);
    else updateLeft(ev.detail.status);
  });

  // setInterval runs slowly in a background tab, so redraw straight away when the tab comes back.
  document.addEventListener("visibilitychange", function () {
    if (ready && startTime > 0 && !document.hidden) tick();
  });
})();