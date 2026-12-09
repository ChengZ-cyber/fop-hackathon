// Admin page: the shop's items (with Delete), a form to add a FOOD or TOY, and every student.
// The backend (ShopManager / UserManager) checks every value and makes the IDs;
// this file only sends the form and shows the tables it gets back.
// APIs used: /api/admin/items, /api/admin/items/add, /api/admin/items/delete, /api/admin/students

(function () {
  var $ = function (id) { return document.getElementById(id); };
  var knownIds = null;      // item IDs shown last time, so a newly added row can be marked

  // Each message shows next to what caused it, so nothing else on the page jumps:
  //   "notice"       under the title, for a table that failed to load
  //   "items-notice" in the Shop items sheet, for Delete
  //   "add-notice"   inside the form, above "Add to shop"
  function notice(where, kind, html) {
    var n = $(where); n.className = "notice" + (kind ? " " + kind : ""); n.innerHTML = html; n.hidden = false;
  }
  function clearNotice(where) { $(where).hidden = true; }
  function kindWord(type) { return type === "FOOD" ? "Food" : type === "TOY" ? "Toy" : type; }
  function plural(n, word) { return n + " " + word + (n === 1 ? "" : "s"); }

  // ---------- shop items ----------
  function renderItems(items) {
    var html = "";
    items.forEach(function (it) {
      var fresh = knownIds && knownIds.indexOf(it.id) < 0;
      html += "<tr" + (fresh ? ' class="fresh"' : "") + ">" +
        '<td class="art">' + itemSVG(it) + "</td>" +
        '<td class="id">' + esc(it.id) + "</td>" +
        '<td class="name">' + esc(it.name) + "<small>" + kindWord(it.type) + "</small></td>" +
        '<td class="effect">' + esc(it.effectText) + "</td>" +
        '<td class="num price">' + it.price + "<small>coins</small></td>" +
        '<td class="act"><button class="btn secondary del" type="button" data-id="' + esc(it.id) + '" data-name="' + esc(it.name) +
        '" aria-label="Delete ' + esc(it.name) + '">Delete</button></td></tr>';
    });
    if (!items.length) html = '<tr class="empty"><td colspan="6">The shop is empty. Add an item with the form.</td></tr>';
    $("items").innerHTML = html;
    $("items-count").textContent = plural(items.length, "item");
    knownIds = items.map(function (it) { return it.id; });
  }

  function loadItems() {
    return api("/api/admin/items").then(function (r) {
      if (!r.ok) { notice("notice", "error", errorHtml(r)); return; }
      renderItems(r.items);
    });
  }

  // Delete asks twice: the first press turns the button into "Really delete?" for a few seconds.
  var armed = null, disarmTimer = 0;
  function disarm() {
    if (!armed) return;
    armed.classList.remove("confirm"); armed.textContent = "Delete"; armed = null;
  }
  $("items").addEventListener("click", function (ev) {
    var btn = ev.target.closest("button.del");
    if (!btn || btn.disabled) return;
    if (armed !== btn) {
      disarm(); clearTimeout(disarmTimer);
      armed = btn; btn.classList.add("confirm"); btn.textContent = "Really delete?";
      disarmTimer = setTimeout(disarm, 4000);
      return;
    }
    clearTimeout(disarmTimer); armed = null;
    clearNotice("items-notice"); clearNotice("add-notice");   // an old "Added ..." would be out of date
    busy(btn, "Deleting…");
    api("/api/admin/items/delete", { itemId: btn.dataset.id }).then(function (r) {
      if (!r.ok) { idle(btn); btn.classList.remove("confirm"); btn.textContent = "Delete"; notice("items-notice", "error", errorHtml(r)); return; }
      notice("items-notice", "", esc(r.message));
      loadItems();
    });
  });

  // ---------- add form ----------
  // FOOD sends the XP number as valueOrEffect; TOY sends the chosen effect name.
  function selectedType() { return document.querySelector('input[name="type"]:checked').value; }
  function showTypeFields() {
    var toy = selectedType() === "TOY";
    $("xp-wrap").hidden = toy;
    $("effect-wrap").hidden = !toy;
  }
  document.querySelectorAll('input[name="type"]').forEach(function (radio) {
    radio.addEventListener("change", showTypeFields);
  });

  $("add-form").addEventListener("submit", function (ev) {
    ev.preventDefault();
    var btn = $("add-btn"), type = selectedType();
    clearNotice("add-notice"); clearNotice("items-notice");   // an old "Removed ..." would be out of date
    busy(btn, "Adding…");
    api("/api/admin/items/add", {
      type: type,
      name: $("f-name").value,
      price: $("f-price").value.trim(),
      valueOrEffect: type === "FOOD" ? $("f-xp").value.trim() : $("f-effect").value
    }).then(function (r) {
      idle(btn);
      if (!r.ok) { notice("add-notice", "error", errorHtml(r)); return; }
      notice("add-notice", "", esc(r.message));
      $("f-name").value = ""; $("f-price").value = ""; $("f-xp").value = "";
      loadItems();
    });
  });

  // ---------- students ----------
  function renderStudents(students) {
    var html = "";
    students.forEach(function (s) {
      var companion = s.companionName
        ? esc(s.companionName) + '<span class="species">' + ({ CAPYBARA: "Capybara", HIGHLAND: "Highland Cow", FROG: "Frog", GHOST: "Ghost", SEAL: "Seal" }[s.species] || s.species) + "</span>"
        : '<span class="muted">No companion yet</span>';
      html += '<tr><td class="who">' + esc(s.username) + "</td><td>" + companion + "</td>" +
        '<td class="num">' + (s.companionName ? s.level : "–") + '</td><td class="num">' + s.coins +
        '</td><td class="num">' + s.streak + '</td><td class="num">' + s.day + "</td></tr>";
    });
    if (!students.length) html = '<tr class="empty"><td colspan="6">No students have registered yet.</td></tr>';
    $("students").innerHTML = html;
    $("students-count").textContent = plural(students.length, "student");
  }

  function loadStudents() {
    return api("/api/admin/students").then(function (r) {
      if (!r.ok) { notice("notice", "error", errorHtml(r)); return; }
      renderStudents(r.students);
    });
  }

  guard("admin").then(function () { loadItems(); loadStudents(); });
})();
