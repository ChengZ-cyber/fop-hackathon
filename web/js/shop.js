// Shop & Inventory page: buy items with coins, see the backpack, use an item.
// Every number shown comes from an API response; this file does no game math.
// Buy is never disabled ahead of time: if the student can't afford an item or
// the backpack is full, the backend's exception is what the page shows.
// APIs used: /api/status, /api/shop, /api/shop/buy, /api/inventory, /api/inventory/use

(function () {
  var $ = function (id) { return document.getElementById(id); };
  var status = null, capacity = 0, bagSize = -1, pending = false;
  var ARROW = '<svg class="arrow" viewBox="0 0 20 20" aria-hidden="true"><path d="M3 10h13M11 5l5 5-5 5"/></svg>';

  function kindWord(type) { return type === "FOOD" ? "Food" : type === "TOY" ? "Toy" : type; }

  // ---------- loading and messages ----------
  // "pending" stops a second Buy/Use while one request is still running.
  function start(btn, label) { pending = true; busy(btn, label); }
  function stop(btn) { pending = false; idle(btn); }
  function notice(kind, html) { var n = $("notice"); n.className = "notice" + (kind ? " " + kind : ""); n.innerHTML = html; n.hidden = false; }
  function clearMessages() { $("notice").hidden = true; $("result").hidden = true; }
  function showError(r) { notice("error", errorHtml(r)); }

  // ---------- tabs ----------
  function selectTab(which, focus) {
    var bag = which === "bag";
    // a message from the other tab ("bag is full", "ate Star Candy") no longer fits
    if (bag === $("panel-bag").hidden) clearMessages();
    $("tab-shop").setAttribute("aria-selected", !bag); $("tab-bag").setAttribute("aria-selected", bag);
    $("tab-shop").tabIndex = bag ? -1 : 0; $("tab-bag").tabIndex = bag ? 0 : -1;
    $("panel-shop").hidden = bag; $("panel-bag").hidden = !bag;
    history.replaceState(null, "", bag ? "#backpack" : "#");
    if (focus) $(bag ? "tab-bag" : "tab-shop").focus();
  }
  $("tab-shop").addEventListener("click", function () { selectTab("shop"); });
  $("tab-bag").addEventListener("click", function () { selectTab("bag"); });
  document.querySelector(".tabs").addEventListener("keydown", function (ev) {
    if (ev.key === "ArrowRight" || ev.key === "ArrowLeft") {
      selectTab($("panel-bag").hidden ? "bag" : "shop", true); ev.preventDefault();
    }
  });

  // ---------- drawing ----------
  function renderShop(shop) {
    $("items").innerHTML = shop.items.map(function (it) {
      return '<li class="item"><div class="art">' + itemSVG(it) + "</div>" +
        "<h3>" + esc(it.name) + '</h3><p class="effect">' + esc(it.effectText) + '</p><p class="kind">' + kindWord(it.type) + "</p>" +
        '<div class="foot"><span class="price">' + it.price + "<small>coins</small></span>" +
        '<button class="btn buy" type="button" data-id="' + esc(it.id) + '" aria-label="Buy ' + esc(it.name) + " for " + it.price + ' coins">Buy</button></div></li>';
    }).join("");
  }

  function renderBag(inv, fresh) {
    capacity = inv.capacity;
    $("slots").style.setProperty("--cap", capacity);
    var html = "";
    for (var i = 0; i < capacity; i++) {
      var it = inv.items[i];
      if (!it) { html += '<li class="slot empty">Empty slot</li>'; continue; }
      html += '<li class="slot' + (fresh && i === inv.items.length - 1 ? " new" : "") + '"><div class="art">' + itemSVG(it) + "</div>" +
        "<h3>" + esc(it.name) + '</h3><p class="effect">' + esc(it.effectText) + '</p><p class="kind">' + kindWord(it.type) + "</p>" +
        '<button class="btn use" type="button" data-slot="' + it.slot + '" aria-label="Use ' + esc(it.name) + '">Use</button></li>';
    }
    $("slots").innerHTML = html;
    var count = $("bag-count");
    count.textContent = inv.items.length + " / " + capacity;
    if (bagSize >= 0 && inv.items.length > bagSize) { count.classList.remove("bump"); void count.offsetWidth; count.classList.add("bump"); }
    bagSize = inv.items.length;
  }

  function renderStatus(st, grow) {
    var c = st.companion;
    $("coins").textContent = st.coins;
    $("coin-fig").textContent = st.coins;
    $("pet-name").textContent = c.name;
    $("pet-sub").textContent = c.stageName + " · Level " + c.level;
    var span = c.xpIntoLevel + c.xpToNext;
    $("xpfill").style.width = (c.xpIntoLevel / span * 100) + "%";
    $("xpbar").setAttribute("aria-valuenow", c.xpIntoLevel);
    $("xpbar").setAttribute("aria-valuemax", span);
    $("xp-line").textContent = "Next mark: Level " + (c.level + 1) + " · " + c.xpToNext + " XP to go";
    var b = [];
    if (st.buffs.xpBoost) b.push("XP boost");
    if (st.buffs.coinBoost) b.push("Coin boost");
    if (st.buffs.streakShield) b.push("Streak shield");
    $("buffs").textContent = b.join(", ");
    status = st;

    var pet = $("pet");
    function draw() {
      pet.innerHTML = companionImg(c.species, c.stage, c.name + " the " + c.stageName);
      pet.style.setProperty("--s", STAGE_SCALE[c.stage]);
    }
    if (grow) setTimeout(function () { draw(); hop(); }, 600); else draw();
  }

  function hop() { var pet = $("pet"); pet.classList.remove("hop"); void pet.offsetWidth; pet.classList.add("hop"); }

  // Speech bubble above the companion's head, kept inside the aside.
  var lastSaid = null;   // what the companion last said, so a resize can re-place it
  function say(text, offline) {
    var bubble = $("bubble"), pet = $("pet"), side = document.querySelector(".side");
    lastSaid = text ? { text: text, offline: offline } : null;
    if (!text) { bubble.hidden = true; return; }
    bubble.innerHTML = esc(text) + (offline ? "<small>Offline reaction</small>" : "");
    bubble.hidden = false;
    var w = pet.offsetWidth, s = STAGE_SCALE[status.companion.stage];
    var left = pet.offsetLeft + w * 0.5 - 30;
    bubble.style.left = Math.max(12, Math.min(left, side.clientWidth - bubble.offsetWidth - 12)) + "px";
    bubble.style.bottom = (side.clientHeight - pet.offsetTop - pet.offsetHeight + w * s * 0.92 + 14) + "px";
    // never let the bubble cover the companion's name, XP line or buffs
    if (bubble.getBoundingClientRect().top < document.querySelector(".who").getBoundingClientRect().bottom + 8) bubble.hidden = true;
  }

  // Reload everything the page shows from the API.
  function refresh(opts) {
    opts = opts || {};
    return Promise.all([api("/api/status"), api("/api/shop"), api("/api/inventory")]).then(function (r) {
      for (var i = 0; i < 3; i++) if (!r[i].ok) { showError(r[i]); return false; }
      renderStatus(r[0], opts.grow);
      renderShop(r[1]);
      renderBag(r[2], opts.freshItem);
      return true;
    });
  }

  // ---------- buying ----------
  $("items").addEventListener("click", function (ev) {
    var btn = ev.target.closest("button.buy");
    if (!btn || pending) return;
    clearMessages(); say("");
    start(btn, "Buying…");
    api("/api/shop/buy", { itemId: btn.dataset.id }).then(function (r) {
      if (!r.ok) { stop(btn); showError(r); return; }
      return refresh({ freshItem: true }).then(function () {
        pending = false;
        notice("", esc(r.message) + ' <button class="link" type="button" id="go-bag">Open backpack</button>');
        $("go-bag").addEventListener("click", function () { selectTab("bag", true); });
        say("Ooh, what did you get me?", false);
      });
    });
  });

  // ---------- using ----------
  $("slots").addEventListener("click", function (ev) {
    var btn = ev.target.closest("button.use");
    if (!btn || pending) return;
    clearMessages(); say("");
    start(btn, "Using…");
    api("/api/inventory/use", { slot: btn.dataset.slot }).then(function (r) {
      if (!r.ok) { stop(btn); showError(r); return; }
      return refresh({ grow: r.evolved }).then(function () {
        pending = false;
        if (r.xpEarned > 0 && !r.evolved) hop();
        var html = '<p class="gain">' + esc(r.message) + "</p>";
        if (r.evolved) html += '<p class="evolved">' + esc(status.companion.name) + " evolved into a <mark>" + esc(r.newStageName) + "</mark>!</p>";
        else if (r.leveledUp) html += '<p class="evolved">Level ' + r.newLevel + "!</p>";
        (r.newChapters || []).forEach(function (ch) {
          html += '<a class="chapter" href="story.html#' + ch.chapterNo + '">New chapter unlocked: Chapter ' + ch.chapterNo + " " + ARROW + "</a>";
        });
        $("result").innerHTML = html; $("result").hidden = false;
        if (r.newChapters && r.newChapters.length && !r.aiAvailable)
          notice("offline", "<b>AI is unavailable right now</b>, so the new chapter is an offline version.");
        setTimeout(function () { say(r.reaction, !r.aiAvailable); }, r.evolved ? 1300 : 150);
      });
    });
  });

  // Re-place the speech bubble when the window changes size (e.g. full screen on a projector).
  var resizeTimer = 0;
  window.addEventListener("resize", function () {
    clearTimeout(resizeTimer);
    resizeTimer = setTimeout(function () { if (lastSaid) say(lastSaid.text, lastSaid.offline); }, 120);
  });
  if (location.hash === "#backpack") selectTab("bag");
  // a resting greeting so the companion is part of the shop from the start
  guard("student").then(function () { return refresh(); })
    .then(function (ok) { if (ok) say("Anything good in the shop today?", false); });
})();
