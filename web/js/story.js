// Story Book: loads the unlocked chapters and pins each one as a note
// beside its level mark on the doorframe. Clicking a note opens it.
// APIs used: /api/story (the chapters), /api/status (the current level, for "unlocks at Lv N").

(function () {
  var $ = function (id) { return document.getElementById(id); };
  var chapters = [], level = 0, current = 0;
  var MIN_STEP = 76;   // slips are ~58px tall; never pack them closer than this
  var TILT = [-2, 1.5, -1, 2, -1.5, 1];   // small fixed tilts so the notes look hand-placed
  var ARROW = '<svg class="arrow" viewBox="0 0 20 20" aria-hidden="true"><path d="M3 10h13M11 5l5 5-5 5"/></svg>';
  var BACK = '<svg class="arrow back" viewBox="0 0 20 20" aria-hidden="true"><path d="M3 10h13M11 5l5 5-5 5"/></svg>';


  var BASE = 56 + 90, TOP = 90;

  // How many slips fit on the frame at the minimum spacing (the "next" slip included).
  function capacity() {
    var h = document.querySelector(".wall").clientHeight;
    return Math.max(5, Math.floor((h - BASE - TOP) / MIN_STEP) + 1);
  }

  // When there are more chapters than fit, show a window of them around the
  // current one, with an "earlier" slip below it and a "later" slip above it.
  function rangeLabel(a, b) { return "Ch " + chapters[a].chapterNo + (b > a ? "–" + chapters[b].chapterNo : ""); }
  function renderSlips(fresh) {
    var ol = $("slips"), html = "", n = chapters.length;
    var room = capacity() - 1, start = 0, end = n;       // room = slots below the "next" slip
    if (n > room) {
      if (current >= n - (room - 1)) { start = n - (room - 1); end = n; }        // near the newest: "earlier" only
      else if (current < room - 1) { start = 0; end = room - 1; }                 // near the oldest: "later" only
      else { var w = room - 2; start = current - Math.floor(w / 2); end = start + w; }
    }
    if (start > 0) {
      html += '<li class="earlier"><span class="line"></span><button class="slip" type="button" data-i="' + (start - 1) +
        '"><b>earlier</b><small>' + rangeLabel(0, start - 1) + "</small></button></li>";
    }
    for (var i = start; i < end; i++) {
      var ch = chapters[i];
      html += '<li' + (i === current ? ' class="on' + (fresh ? " fresh" : "") + '"' : "") + '><span class="line"></span><button class="slip" type="button" data-i="' + i + '" style="--r:' + TILT[i % TILT.length] + 'deg"' +
        (i === current ? ' aria-current="true"' : "") + "><b>Ch " + ch.chapterNo + "</b><small>Lv " + ch.level + "</small></button></li>";
    }
    if (end < n) {
      html += '<li class="later"><span class="line"></span><button class="slip" type="button" data-i="' + end +
        '"><b>later</b><small>' + rangeLabel(end, n - 1) + "</small></button></li>";
    }
    html += '<li class="next"><span class="line"></span><span class="slip"><b>next chapter</b><small>' +
      (level ? "unlocks at Lv " + (level + 1) : "keep studying") + "</small></span></li>";
    ol.innerHTML = html;
    placeSlips();
  }

  // Same spacing idea as the Home marks: evenly up the frame from the floor.
  function placeSlips() {
    var wall = document.querySelector(".wall"), items = $("slips").children, n = items.length;
    var step = Math.max(MIN_STEP, Math.min(150, (wall.clientHeight - BASE - TOP) / Math.max(1, n - 1)));
    for (var i = 0; i < n; i++) items[i].style.bottom = (BASE + i * step) + "px";
  }

  function fill(fresh) {
    var ch = chapters[current];
    $("ch-mark").textContent = "Lv " + ch.level;
    $("ch-title").textContent = "Chapter " + ch.chapterNo;
    $("ch-offline").hidden = ch.fromAI;
    $("ch-text").innerHTML = ch.text.split("\n\n").map(function (p) { return "<p>" + esc(p) + "</p>"; }).join("");
    $("ch-text").scrollTop = 0;   // a long chapter scrolls inside the note: start each one at the top
    var prev = chapters[current - 1], next = chapters[current + 1];
    $("prev").hidden = !prev;
    if (prev) $("prev").innerHTML = BACK + " Chapter " + prev.chapterNo;
    var nb = $("next");
    nb.disabled = !next; nb.classList.toggle("locked", !next);
    nb.innerHTML = next ? "Chapter " + next.chapterNo + " " + ARROW
                        : "Chapter " + (ch.chapterNo + 1) + (level ? " · unlocks at Lv " + (level + 1) : " · locked");
    renderSlips(fresh);
    history.replaceState(null, "", "#" + ch.chapterNo);
  }

  // Swap notes: pull the old one off the wall, press the new one on,
  // starting from roughly the height of the slip that was clicked.
  function go(i) {
    if (i < 0 || i >= chapters.length || i === current) return;
    var note = $("note"), slip = document.querySelector('.slip[data-i="' + i + '"]');
    if (slip) {
      var dy = slip.getBoundingClientRect().top - note.getBoundingClientRect().top - 60;
      note.style.setProperty("--from-y", Math.max(-40, Math.min(24, dy)) + "px");
    }
    note.classList.remove("in"); note.classList.add("out");
    setTimeout(function () {
      current = i; fill(true);
      note.classList.remove("out"); void note.offsetWidth; note.classList.add("in");
    }, 220);
  }

  $("prev").addEventListener("click", function () { go(current - 1); });
  $("next").addEventListener("click", function () { go(current + 1); });
  $("slips").addEventListener("click", function (ev) {
    var b = ev.target.closest("button.slip"); if (b) go(+b.dataset.i);
  });
  document.addEventListener("keydown", function (ev) {
    if (ev.altKey || ev.ctrlKey || ev.metaKey) return;   // leave browser shortcuts alone
    if (ev.key === "ArrowRight") go(current + 1);
    if (ev.key === "ArrowLeft") go(current - 1);
  });
  window.addEventListener("resize", function () { if (chapters.length) renderSlips(); });

  // No chapters yet (a brand-new companion): an empty note and only the "next chapter" slip.
  function empty() {
    $("ch-title").textContent = "No chapters yet";
    $("ch-mark").textContent = "";
    $("ch-text").innerHTML = "<p>The first chapter unlocks at your companion's next level-up. Log some study on Home to get there.</p>";
    $("prev").hidden = true;
    var nb = $("next"); nb.disabled = true; nb.classList.add("locked");
    nb.innerHTML = "Chapter 1" + (level ? " · unlocks at Lv " + (level + 1) : " · locked");
    $("slips").innerHTML = '<li class="next"><span class="line"></span><span class="slip"><b>next chapter</b><small>' +
      (level ? "unlocks at Lv " + (level + 1) : "keep studying") + "</small></span></li>";
    placeSlips();
  }

  // The chapter list plus the status (for the companion's current level).
  guard("student").then(function () {
    return Promise.all([api("/api/story"), api("/api/status")]);
  }).then(function (r) {
    var story = r[0], status = r[1];
    if (!story.ok) { $("ch-title").textContent = story.error; $("ch-text").innerHTML = "<p>" + esc(story.message) + "</p>"; return; }
    chapters = story.chapters;
    level = status.ok ? status.companion.level : 0;
    if (status.ok) $("coins").textContent = status.coins;   // coins pill, same as the other pages
    if (!chapters.length) { empty(); return; }
    var want = parseInt(location.hash.slice(1), 10);
    current = chapters.length - 1;
    chapters.forEach(function (ch, i) { if (ch.chapterNo === want) current = i; });
    fill();
  });
})();
