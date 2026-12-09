// Home page: shows the companion and today's numbers, and runs the
// "type a sentence -> AI parses it -> confirm -> log" flow, plus Next Day.
// Every number shown comes from an API response; this file does no game math.
// APIs used: /api/status, /api/study/parse, /api/study/log, /api/day/next
// It also gives timer.js and feedback.js window.homeHooks and two page events
// ("studypal:status", "studypal:logged"), see docs/phase3-plan.md section 5.

(function () {
  var $ = function (id) { return document.getElementById(id); };
  var status = null;          // last /api/status response
  var sessionEntries = [];    // what was logged while this page was open

  function moodWord(m) { return { HAPPY: "happy", NORMAL: "normal", TIRED: "tired" }[m] || String(m).toLowerCase(); }

  // ---------- messages ----------
  function notice(kind, html) {
    var n = $("notice"); n.className = "notice" + (kind ? " " + kind : ""); n.innerHTML = html; n.hidden = false;
  }
  function clearNotice() { $("notice").hidden = true; }
  function showError(r) { notice("error", errorHtml(r)); }

  // ---------- one request at a time ----------
  // A real AI reply can take ~30 s. While one request runs, the other buttons in the log
  // panel (timer, Next Day, ...) are disabled too, so Next Day can't run in the middle of a log.
  var held = [];
  function holdOthers(except) {
    held = [].filter.call(document.querySelectorAll(".log button, .day-row button"), function (b) {
      return b !== except && !b.disabled;
    });
    held.forEach(function (b) { b.disabled = true; });
  }
  function releaseOthers() {
    held.forEach(function (b) { b.disabled = false; });
    held = [];
  }
  function start(btn, label) { busy(btn, label); holdOthers(btn); }
  function done(btn) { idle(btn); releaseOthers(); }

  // ---------- drawing ----------

  var MARK_MIN_STEP = 56;   // marks are never packed closer than this (px)
  var MARK_MAX_STEP = 160;  // and never spread further apart than this

  // The space on the wall the marks may use: from just above the floor
  // up to just under the companion's name.
  function markSpace() {
    var wall = document.querySelector(".wall"), who = document.querySelector(".who");
    var base = 56 + 70, top = who.offsetTop + who.offsetHeight + 36;
    return { base: base, height: Math.max(0, wall.clientHeight - base - top) };
  }

  // One pencil mark per level reached, plus a dashed mark for the next level.
  // Levels have no cap, so when there are more marks than fit at MARK_MIN_STEP,
  // only the newest ones are drawn and one "earlier" mark at the bottom stands
  // for the rest (the same idea as the "earlier" slip on the Story page).
  // fresh = { level, day } when a level was just reached: that mark draws in.
  function renderMarks(level, fresh) {
    var marks = $("marks"); marks.innerHTML = "";
    var evolveAt = STAGE_LEVELS.indexOf(level + 1) > 0;
    var room = Math.max(3, Math.floor(markSpace().height / MARK_MIN_STEP) + 1);  // rows that fit
    var total = level + 1, first = 1;                                           // marks Lv 1 .. level+1
    if (total > room) {
      first = total - (room - 2);   // keep one row for the "earlier" mark
      var hidden = first - 1;
      var earlier = document.createElement("li");
      earlier.className = "earlier";
      earlier.innerHTML = '<span class="line"></span><span class="label">Lv 1' + (hidden > 1 ? "–" + hidden : "") +
        '<span class="sr"> (earlier marks)</span></span>';
      marks.appendChild(earlier);
    }
    for (var lv = first; lv <= total; lv++) {
      var li = document.createElement("li");
      var label = "Lv " + lv;
      if (lv === total) { li.className = "future"; label += evolveAt ? " · evolves" : ""; }
      if (fresh && lv === fresh.level) { li.className = "fresh"; label += " · Day " + fresh.day + "!"; }
      li.dataset.level = lv;
      li.innerHTML = '<span class="line"></span><span class="label">' + label + "</span>";
      marks.appendChild(li);
    }
    placeMarks();
  }

  // Spread the marks evenly up the frame so the top one never hits the name block.
  function placeMarks() {
    var space = markSpace(), items = $("marks").children, n = items.length;
    var step = Math.min(MARK_MAX_STEP, space.height / Math.max(1, n - 1));
    for (var i = 0; i < n; i++) items[i].style.bottom = (space.base + i * step) + "px";
  }

  // The three evolution stages side by side on one small floor.
  function renderStages(species, stage, evolved) {
    var ol = $("stages"), names = STAGE_NAMES[species] || STAGE_NAMES.CAPYBARA;
    ol.innerHTML = "";
    for (var i = 0; i < 3; i++) {
      var li = document.createElement("li");
      li.className = i < stage ? "past" : i === stage ? "current" : "locked";
      if (evolved && i === stage) li.className += " evolved";
      var range = i < 2 ? "Lv " + STAGE_LEVELS[i] + "–" + (STAGE_LEVELS[i + 1] - 1) : "Lv " + STAGE_LEVELS[i] + "+";
      li.innerHTML = '<div class="mini"><div style="--k:' + STAGE_SCALE[i] + '">' +
        companionImg(species, i, names[i]) + '</div></div><span class="cap">' + names[i] + "<br>" + range + "</span>";
      ol.appendChild(li);
    }
  }

  // The day tape: minutes logged today. With a daily target it fills up to the target;
  // without one it is just today's sessions side by side (numbers from the API).
  function renderTape(today, target, fresh) {
    var limit = Math.max(target, today, 1);
    var tape = $("tape"); tape.innerHTML = "";
    var before = fresh ? today - fresh : today;
    if (before > 0) tape.insertAdjacentHTML("beforeend", '<span style="width:' + (before / limit * 100) + '%"></span>');
    if (fresh) tape.insertAdjacentHTML("beforeend", '<span class="new" style="width:' + (fresh / limit * 100) + '%"></span>');
  }

  function renderEntries(today) {
    var ul = $("entries"), earlier = today, html = "";
    sessionEntries.forEach(function (e) { earlier -= e.minutes; });
    if (earlier > 0) html += '<li><span class="muted">Earlier today</span><span class="t">' + earlier + " min</span></li>";
    sessionEntries.forEach(function (e) {
      html += "<li><span>" + esc(e.subject) + ' <span class="muted">· ' + moodWord(e.mood) + '</span></span><span class="t">' + e.minutes + " min</span></li>";
    });
    ul.innerHTML = html;
    renderLeft(status);
  }

  // Next to "Today's log": how far the daily target is (the numbers come from /api/status).
  function renderLeft(st) {
    var left = $("left");
    if (!st.dailyTarget) { left.textContent = "No daily target"; return; }
    left.innerHTML = st.targetReached ? '<mark class="reached">Target reached!</mark>' : st.targetLeft + " min to your target";
  }

  function drawPet(c) {
    var pet = $("pet");
    pet.innerHTML = companionImg(c.species, c.stage, c.name + " the " + c.stageName);
    pet.style.setProperty("--s", STAGE_SCALE[c.stage]);
  }

  // opts.fresh = new level mark, opts.grow = evolved, opts.freshMinutes = just-logged minutes
  function renderStatus(st, opts) {
    opts = opts || {};
    var c = st.companion;
    $("coins").textContent = st.coins;
    $("day").textContent = st.day;
    $("streak").textContent = st.streak;
    $("minutes").textContent = st.todayMinutes;
    $("limit").textContent = st.dailyTarget ? "/" + st.dailyTarget : "";
    $("minutes-label").textContent = st.dailyTarget ? "of daily target" : "minutes today";
    $("pet-name").textContent = c.name;
    $("pet-sub").textContent = c.stageName + " · Level " + c.level;
    document.title = "StudyPal · " + c.name;

    var span = c.xpIntoLevel + c.xpToNext;
    $("xpfill").style.width = (c.xpIntoLevel / span * 100) + "%";
    $("xpbar").setAttribute("aria-valuenow", c.xpIntoLevel);
    $("xpbar").setAttribute("aria-valuemax", span);
    $("next-title").textContent = "Next mark: Level " + (c.level + 1);
    $("xp-line").textContent = c.xpIntoLevel + " / " + span + " XP · " + c.xpToNext + " XP to go";

    var b = [];
    if (st.buffs.xpBoost) b.push("XP boost");
    if (st.buffs.coinBoost) b.push("Coin boost");
    if (st.buffs.streakShield) b.push("Streak shield");
    $("buffs").textContent = b.join(", ");

    renderMarks(c.level, opts.fresh);
    renderStages(c.species, c.stage, opts.grow);
    renderTape(st.todayMinutes, st.dailyTarget, opts.freshMinutes);
    status = st;
    renderEntries(st.todayMinutes);

    if (opts.grow) {
      // Let the pencil mark draw first, then the companion grows to its new stage.
      setTimeout(function () {
        var pet = $("pet");
        drawPet(c);
        pet.classList.remove("hop"); void pet.offsetWidth; pet.classList.add("hop");
      }, 750);
    } else {
      drawPet(c);
    }
    emit("studypal:status", { status: st });
  }

  // ---------- hooks for timer.js and feedback.js (docs/phase3-plan.md section 5) ----------

  // Sends a page event that other scripts can listen to with document.addEventListener.
  // CustomEvent is a browser built-in: it carries our data in ev.detail.
  function emit(name, detail) {
    document.dispatchEvent(new CustomEvent(name, { detail: detail }));
  }

  // Opens the confirm form with some fields already filled in (used by the study timer).
  // prefill = { minutes: 25, subject: "", mood: "NORMAL" }; subject and mood may be left out.
  // Logging, loading and errors are then handled by the confirm-form submit handler below.
  function openConfirm(prefill) {
    prefill = prefill || {};
    clearNotice(); $("result").hidden = true;
    $("confirm-lead").textContent = "Timer stopped at " + prefill.minutes + " min. What did you study?";
    $("f-minutes").value = prefill.minutes;
    $("f-subject").value = prefill.subject || "";
    $("f-mood").value = prefill.mood || "NORMAL";
    $("ask-form").hidden = true; $("confirm-form").hidden = false;
    $("f-subject").focus();
  }

  // username is "" until the login check finishes; it is filled in before the
  // first "studypal:status" event, so read it there (not when your file loads).
  window.homeHooks = {
    username: "",
    getStatus: function () { return status; },   // latest /api/status reply, or null before it loads
    openConfirm: openConfirm
  };

  // Speech bubble above the companion's head, kept inside the wall.
  // It never covers the name and stage line (DESIGN.md). A long reply (the real AI writes
  // more than the offline lines) is tried in wider bubbles, which have fewer lines and so
  // are shorter. Best: clear of the name AND the level-mark labels. Next best: clear of the
  // name only. If no width clears the name, the bubble is hidden.
  var lastSaid = null;   // what the companion last said, so a resize can re-place it
  var BUBBLE_WIDTHS = [280, 330, 380, 430, 480];
  function say(text, offline) {
    var bubble = $("bubble"), pet = $("pet"), wall = document.querySelector(".wall");
    lastSaid = text ? { text: text, offline: offline } : null;
    if (!text) { bubble.hidden = true; return; }
    bubble.innerHTML = esc(text) + (offline ? "<small>Offline reaction</small>" : "");
    bubble.hidden = false;
    var nameBottom = document.querySelector(".who").getBoundingClientRect().bottom;
    var fallback = -1;   // first width that clears the name but covers a label
    for (var i = 0; i < BUBBLE_WIDTHS.length; i++) {
      placeBubble(bubble, pet, wall, BUBBLE_WIDTHS[i]);
      if (bubble.getBoundingClientRect().top < nameBottom + 8) continue;   // covers the name
      if (!coversMarkLabel(bubble)) return;                                // clear of everything
      if (fallback < 0) fallback = i;
    }
    if (fallback >= 0) placeBubble(bubble, pet, wall, BUBBLE_WIDTHS[fallback]);
    else bubble.hidden = true;
  }

  // Puts the bubble above the companion's head at one width (never wider than the wall
  // allows), moved right past any level-mark label at the same height when there is room.
  function placeBubble(bubble, pet, wall, width) {
    var w = pet.offsetWidth, s = STAGE_SCALE[status.companion.stage];
    bubble.style.maxWidth = Math.min(width, wall.clientWidth - 32) + "px";
    bubble.style.bottom = (wall.clientHeight - pet.offsetTop - pet.offsetHeight + w * s * 0.92 + 14) + "px";
    var left = Math.max(pet.offsetLeft + w * 0.5 - 30, clearOfMarks(bubble, wall));
    bubble.style.left = Math.max(16, Math.min(left, wall.clientWidth - bubble.offsetWidth - 16)) + "px";
  }

  // The left edge (in wall pixels) the bubble needs so it does not cover a level mark's
  // label at the same height, e.g. a long "Lv 5 · Day 8!". 0 when no label is in the way.
  // 20px spare: the newest label may still be sliding in from 8px to the left.
  function clearOfMarks(bubble, wall) {
    var b = bubble.getBoundingClientRect(), wallLeft = wall.getBoundingClientRect().left, need = 0;
    var labels = document.querySelectorAll("#marks .label");
    for (var i = 0; i < labels.length; i++) {
      var r = labels[i].getBoundingClientRect();
      if (r.bottom > b.top && r.top < b.bottom) need = Math.max(need, r.right - wallLeft + 20);
    }
    return need;
  }

  // True if the bubble, where it is now, overlaps a level-mark label.
  function coversMarkLabel(bubble) {
    var b = bubble.getBoundingClientRect(), labels = document.querySelectorAll("#marks .label");
    for (var i = 0; i < labels.length; i++) {
      var r = labels[i].getBoundingClientRect();
      if (r.bottom > b.top && r.top < b.bottom && r.right > b.left && r.left < b.right) return true;
    }
    return false;
  }

  // ---------- flows ----------
  function refresh(opts) {
    return api("/api/status").then(function (st) {
      if (!st.ok) { showError(st); return; }
      renderStatus(st, opts);
    });
  }

  // What the companion says when the AI could not find the subject and/or the minutes
  // in the sentence. Display text only, in each companion's own voice.
  var ASK_LINES = {
    CAPYBARA: {
      subject: "No rush... but what did we study? Type the subject.",
      minutes: "Nice and calm. How long was that? Fill in the minutes.",
      both: "Take your time. What did you study, and for how long?"
    },
    HIGHLAND: {
      subject: "Um... what subject was it? Could you type it?",
      minutes: "How long did you study? I'd like to know.",
      both: "Sorry to ask... what did you study, and for how long?"
    },
    FROG: {
      subject: "Ribbit! What did we study? Type the subject!",
      minutes: "Hop hop! How many minutes was that?",
      both: "Ribbit? Tell me what you studied and for how long!"
    },
    GHOST: {
      subject: "Boo... what subject was that? Type it in, gently.",
      minutes: "How long did you study? Fill in the minutes.",
      both: "Boo? What did you study, and for how long?"
    },
    SEAL: {
      subject: "*flap flap* What did we study? Type the subject!",
      minutes: "Yay! How long was it? Fill in the minutes!",
      both: "Ooh! What did you study, and for how long?"
    }
  };
  // Makes the companion ask for a blank subject/minutes. Returns the first blank box, or null.
  function askForMissing(r) {
    var noSubject = !r.subject, noMinutes = r.minutes === "" || r.minutes == null;
    if (!noSubject && !noMinutes) return null;
    var lines = ASK_LINES[status.companion.species] || ASK_LINES.CAPYBARA;
    say(noSubject && noMinutes ? lines.both : noSubject ? lines.subject : lines.minutes);
    return noSubject ? $("f-subject") : $("f-minutes");
  }

  // Step 1: send the sentence to the AI, then show what it understood for the student to confirm.
  // If the AI is down (or answered badly) the reply has fallback:true -> empty manual form instead.
  $("ask-form").addEventListener("submit", function (ev) {
    ev.preventDefault();
    var btn = $("ask-btn"); clearNotice(); $("result").hidden = true;
    start(btn, "Reading…");
    api("/api/study/parse", { text: $("ask").value }).then(function (r) {
      done(btn);
      if (r.ok) {
        $("confirm-lead").textContent = "Here's what I understood. Fix anything that's wrong.";
        $("f-subject").value = r.subject; $("f-minutes").value = r.minutes; $("f-mood").value = r.mood;
        // the sentence left something out ("one hour" has no subject): the companion asks for it
        var missing = askForMissing(r);
        if (missing) {
          $("ask-form").hidden = true; $("confirm-form").hidden = false;
          missing.focus();
          return;
        }
      } else if (r.fallback) {
        if (r.error === "AIServiceException") {
          // the AI could not be reached at all
          notice("offline", "<b>AI is unavailable right now</b>, so fill in your session yourself.<br>" + errorHtml(r));
        } else {
          // the AI works, but the sentence was not a study session (e.g. "hello")
          notice("", "<b>I couldn't read that sentence</b>, so fill in your session yourself.<br>" + errorHtml(r));
          say((ASK_LINES[status.companion.species] || ASK_LINES.CAPYBARA).both);
        }
        $("confirm-lead").textContent = "What did you study?";
        $("f-subject").value = ""; $("f-minutes").value = ""; $("f-mood").value = "NORMAL";
      } else { showError(r); return; }
      $("ask-form").hidden = true; $("confirm-form").hidden = false;
      (r.ok ? $("log-btn") : $("f-subject")).focus();
    });
  });

  $("cancel-btn").addEventListener("click", function () {
    $("confirm-form").hidden = true; $("ask-form").hidden = false; clearNotice(); say(""); $("ask").focus();
  });

  // Step 2: log the confirmed session. The backend works out XP, coins, level-ups,
  // evolution and new chapters; the page only shows the StudyResult it sends back.
  $("confirm-form").addEventListener("submit", function (ev) {
    ev.preventDefault();
    var btn = $("log-btn"); clearNotice();
    var entry = { subject: $("f-subject").value.trim(), minutes: $("f-minutes").value.trim(), mood: $("f-mood").value };
    start(btn, "Logging…");
    api("/api/study/log", entry).then(function (r) {
      if (!r.ok) { done(btn); showError(r); return; }
      return api("/api/status").then(function (st) {
        done(btn);
        if (!st.ok) { showError(st); return; }
        // the backend accepted these minutes, so list them in today's log
        entry.minutes = parseInt(entry.minutes, 10);
        sessionEntries.push(entry);
        $("confirm-form").hidden = true; $("ask-form").hidden = false; $("ask").value = "";
        var before = status;   // the status from before this log, for feedback.js animations
        renderStatus(st, {
          fresh: r.leveledUp ? { level: r.newLevel, day: st.day } : null,
          grow: r.evolved, freshMinutes: entry.minutes
        });
        setTimeout(function () { say(r.reaction, !r.aiAvailable); }, r.evolved ? 1500 : 200);
        if (!r.aiAvailable) {
          notice("offline", "<b>AI is unavailable right now</b>, so " + esc(st.companion.name) +
            "'s reaction" + (r.newChapters && r.newChapters.length ? " and the new chapter are offline versions." : " is an offline version."));
        }
        var html = '<p class="gain">' + esc(r.message) + "</p>";
        if (r.evolved) html += '<p class="evolved">' + esc(st.companion.name) + " evolved into a <mark>" + esc(r.newStageName) + "</mark>!</p>";
        else if (r.leveledUp) html += '<p class="evolved">Level ' + r.newLevel + "!</p>";
        if (r.targetBonus) html += '<p class="evolved">Daily target reached! <mark>+' + r.targetBonus + " bonus coins</mark></p>";
        (r.newChapters || []).forEach(function (ch) {
          html += '<a class="chapter" href="story.html#' + ch.chapterNo + '">New chapter unlocked: Chapter ' + ch.chapterNo +
            ' <svg class="arrow" viewBox="0 0 20 20" aria-hidden="true"><path d="M3 10h13M11 5l5 5-5 5"/></svg></a>';
        });
        $("result").innerHTML = html; $("result").hidden = false;
        emit("studypal:logged", { result: r, entry: entry, status: st, before: before });
      });
    });
  });

  // Next Day: the backend moves the day on and updates the streak; its message says what happened.
  $("next-day").addEventListener("click", function () {
    var btn = this; clearNotice(); say(""); $("result").hidden = true;
    start(btn, "Sleeping…");
    api("/api/day/next", {}).then(function (r) {
      done(btn);
      if (!r.ok) { showError(r); return; }
      sessionEntries = [];
      notice("", esc(r.message));
      refresh();
    });
  });

  // A different wall height fits a different number of marks, so redraw them (no draw-in animation).
  // The bubble is placed again too, repeating the last line said (DESIGN.md).
  window.addEventListener("resize", function () {
    if (!status) return;
    renderMarks(status.companion.level);
    if (lastSaid) say(lastSaid.text, lastSaid.offline);
  });
  guard("student").then(function (me) {
    if (me && me.username) window.homeHooks.username = me.username;
    refresh();
  });
})();
