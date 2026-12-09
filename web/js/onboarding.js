// Questions after choosing a companion: page theme, daily target (and how many minutes),
// study level, exam (and in how many days). One question at a time; the companion asks it in a bubble.
// The answers are only collected here: /api/profile checks and saves them, and the backend
// uses them (target bonus on Home, the student's level and exam in the AI prompts).
// "Skip for now" saves empty answers, so the questions are not asked again.
// APIs used: /api/me (through guard), /api/status (the companion picture), /api/profile

(function () {
  var $ = function (id) { return document.getElementById(id); };

  // What the student picked so far ("" / null = not answered yet)
  var answers = { theme: "matcha", wantTarget: null, target: "", level: "", wantExam: null, examIn: "" };

  // The questions in order. "when" hides a follow-up question that does not apply.
  var STEPS = [
    { id: "theme", say: "Pick a look for our room!", hint: "You can change it any time in Settings." },
    { id: "want", say: "Want a daily study target?", hint: "I'll keep an eye on it. Reach it for a coin bonus!" },
    { id: "minutes", say: "How many minutes a day?", hint: "You can always study more.",
      when: function () { return answers.wantTarget !== false; } },   // unanswered yet: still shown
    { id: "level", say: "Where are you in your studies?", hint: "" },
    { id: "exam", say: "Got an exam coming up?", hint: "" },
    { id: "days", say: "In how many days is the big day?", hint: "It counts down each time you press Next Day.",
      when: function () { return answers.wantExam !== false; } }
  ];
  var LEVELS = [
    ["HIGH_SCHOOL", "High school", ""], ["UNDERGRAD", "College / Uni", "Undergrad"],
    ["MASTERS", "Master's", ""], ["PHD", "PhD", ""],
    ["WORKING", "Working professional", ""], ["OTHER", "Other", "Gap year, exam prep, career switch, just for fun..."]
  ];
  // ids match Student.THEMES and the [data-theme] blocks in style.css
  var THEMES = [["matcha", "Matcha"], ["midnight", "Midnight"], ["oak", "Oak Wood"], ["night", "Night Study"], ["sakura", "Sakura"]];
  var MINUTE_CHOICES = [["30", "easy"], ["60", "steady"], ["90", "serious"], ["120", "exam mode"]];
  var current = 0;

  function applies(i) { return !STEPS[i].when || STEPS[i].when(); }
  function nextIndex(i, dir) {
    for (var j = i + dir; j >= 0 && j < STEPS.length; j += dir) if (applies(j)) return j;
    return -1;
  }

  function notice(kind, html) { var n = $("notice"); n.className = "notice" + (kind ? " " + kind : ""); n.innerHTML = html; n.hidden = false; }
  function clearNotice() { $("notice").hidden = true; }

  // One choice row (radio inside a label, so the whole row is clickable)
  function opt(name, value, title, sub, checked) {
    return '<label class="opt"><input type="radio" name="' + name + '" value="' + esc(value) + '"' + (checked ? " checked" : "") +
      '><span class="txt"><b>' + esc(title) + "</b>" + (sub ? "<small>" + esc(sub) + "</small>" : "") +
      '</span><span class="dot" aria-hidden="true"></span></label>';
  }

  // ---------- drawing one question ----------
  function render() {
    var step = STEPS[current], html = "";
    $("question").textContent = step.say;
    $("hint").textContent = step.hint;
    var say = $("say"); say.style.animation = "none"; void say.offsetWidth; say.style.animation = "";   // replay write-in
    clearNotice();

    if (step.id === "theme") {
      html = '<fieldset class="themes" id="themes"><legend class="sr">' + step.say + "</legend>";
      THEMES.forEach(function (t) {
        html += '<label class="theme" data-theme="' + t[0] + '"><input type="radio" name="theme" value="' + t[0] + '"' +
          (answers.theme === t[0] ? " checked" : "") + '><span class="scene" aria-hidden="true"><span class="jamb"></span>' +
          '<span class="pill"></span><span class="line"></span><span class="floorline"></span></span>' +
          '<span class="name">' + t[1] + '<span class="dot" aria-hidden="true"></span></span></label>';
      });
      html += "</fieldset>";
    } else if (step.id === "want") {
      html = '<fieldset class="opts"><legend class="sr">' + step.say + "</legend>" +
        opt("want", "yes", "Yes, give me a target", "You pick the minutes next", answers.wantTarget === true) +
        opt("want", "no", "No target", "Just log whatever I study", answers.wantTarget === false) + "</fieldset>";
    } else if (step.id === "minutes") {
      var custom = answers.target;
      html = '<fieldset class="opts chips"><legend class="sr">' + step.say + "</legend>";
      MINUTE_CHOICES.forEach(function (m) {
        if (answers.target === m[0]) custom = "";
        html += '<label class="opt"><input type="radio" name="minutes" value="' + m[0] + '"' + (answers.target === m[0] ? " checked" : "") +
          "><span><b>" + m[0] + "</b><small>min · " + m[1] + "</small></span></label>";
      });
      html += '</fieldset><label class="custom">or my own: <input class="field" id="custom" inputmode="numeric" placeholder="e.g. 45" value="' +
        esc(custom) + '"> min</label>';
    } else if (step.id === "level") {
      html = '<fieldset class="opts two"><legend class="sr">' + step.say + "</legend>";
      LEVELS.forEach(function (l) { html += opt("level", l[0], l[1], l[2], answers.level === l[0]); });
      html += "</fieldset>";
    } else if (step.id === "exam") {
      html = '<fieldset class="opts"><legend class="sr">' + step.say + "</legend>" +
        opt("exam", "yes", "Yes, I have a deadline", "", answers.wantExam === true) +
        opt("exam", "no", "Not right now", "", answers.wantExam === false) + "</fieldset>";
    } else if (step.id === "days") {
      html = '<label class="num">In <input class="field" id="days" inputmode="numeric" value="' + esc(answers.examIn || "14") + '"> days</label>';
    }
    $("answer").innerHTML = html;

    // a theme card puts the whole page in that theme right away
    if (step.id === "theme") {
      $("themes").addEventListener("change", function (ev) { answers.theme = ev.target.value; applyTheme(answers.theme); });
    }

    // custom minutes and the chips exclude each other
    if (step.id === "minutes") {
      $("custom").addEventListener("input", function () {
        document.querySelectorAll('input[name="minutes"]').forEach(function (r) { r.checked = false; });
      });
      document.querySelectorAll('input[name="minutes"]').forEach(function (r) {
        r.addEventListener("change", function () { $("custom").value = ""; });
      });
    }

    var steps = "";
    for (var i = 0; i < STEPS.length; i++) steps += '<li class="' + (i <= current ? "on" : "") + (applies(i) ? "" : " skip") + '"></li>';
    $("steps").innerHTML = steps;
    $("back").textContent = nextIndex(current, -1) < 0 ? "Skip for now" : "Back";
    $("next").textContent = nextIndex(current, 1) < 0 ? "Start studying" : "Next";

    var first = document.querySelector("#answer input:checked") || document.querySelector("#answer input");
    if (first) first.focus();
  }

  // ---------- reading the answer on this page ----------
  // Returns false (and says why) when nothing was picked yet. Ranges are checked by the backend.
  function readAnswer() {
    var id = STEPS[current].id, picked = document.querySelector("#answer input[type=radio]:checked");
    if (id === "theme") { if (picked) answers.theme = picked.value; }
    else if (id === "want") { if (!picked) return need(); answers.wantTarget = picked.value === "yes"; }
    else if (id === "exam") { if (!picked) return need(); answers.wantExam = picked.value === "yes"; }
    else if (id === "level") { if (!picked) return need(); answers.level = picked.value; }
    else if (id === "minutes") {
      var own = $("custom").value.trim();
      if (picked) answers.target = picked.value;
      else if (own) answers.target = own;
      else return need("Pick a number of minutes, or type your own.");
    } else if (id === "days") {
      var d = $("days").value.trim();
      if (!d) return need("Type in how many days until the exam.");
      answers.examIn = d;
    }
    return true;
  }
  function need(text) { notice("error", esc(text || "Pick one to continue.")); return false; }

  // ---------- saving ----------
  function save(body, btn, label) {
    busy(btn, label);
    $("back").disabled = true;
    api("/api/profile", body).then(function (r) {
      if (!r.ok) { idle(btn); $("back").disabled = false; notice("error", errorHtml(r)); return; }
      location.href = "home.html";
    });
  }

  $("form").addEventListener("submit", function (ev) {
    ev.preventDefault();
    if (!readAnswer()) return;
    var n = nextIndex(current, 1);
    if (n >= 0) { current = n; render(); return; }
    save({
      dailyTarget: answers.wantTarget ? answers.target : "0",
      studyLevel: answers.level,
      examInDays: answers.wantExam ? answers.examIn : "0",
      theme: answers.theme
    }, $("next"), "Saving…");
  });

  $("back").addEventListener("click", function () {
    var p = nextIndex(current, -1);
    if (p >= 0) { current = p; render(); return; }
    // first question: skip all of them (no target, nothing for the AI)
    save({ dailyTarget: "0", studyLevel: "", examInDays: "0", theme: answers.theme }, $("back"), "Skipping…");
  });

  // Only a student with a companion who has not answered yet stays on this page.
  guard("onboarding").then(function (me) {
    answers.theme = me.theme || "matcha";
    return api("/api/status");
  }).then(function (st) {
    if (st.ok && st.companion) {
      $("pet").innerHTML = companionImg(st.companion.species, st.companion.stage, st.companion.name);
      document.title = "StudyPal · " + st.companion.name + " has a few questions";
    }
    render();
  });
})();
