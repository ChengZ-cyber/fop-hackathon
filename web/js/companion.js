// Create Companion page.
// The student picks one of five companions (radio cards) and types a name, then
// /api/companion/create makes the companion and the page moves on to Home.
// The backend checks everything (species must be one of the five, name 1-12
// characters with no "|"): a bad name comes back as InvalidInputException and is
// shown as "ExceptionName: message". JS only changes labels and plays the hop.
// APIs used: /api/me (through guard), /api/companion/create

(function () {
  var $ = function (id) { return document.getElementById(id); };
  var WORD = { CAPYBARA: "capybara", HIGHLAND: "highland calf", FROG: "frog", GHOST: "ghost", SEAL: "seal" };

  function species() { return document.querySelector('input[name="species"]:checked').value; }

  function notice(html) { var n = $("notice"); n.className = "notice error"; n.innerHTML = html; n.hidden = false; }
  function clearNotice() { $("notice").hidden = true; }

  // "Name your capybara" / "Meet Mochi": the label and button follow the choice and the name.
  function relabel() {
    var word = WORD[species()], name = $("name").value.trim();
    $("name-label").textContent = "Name your " + word;
    $("submit").textContent = name ? "Meet " + name : "Meet your " + word;
  }

  // The chosen card's baby hops once.
  function hop(card) {
    card.classList.remove("hop"); void card.offsetWidth; card.classList.add("hop");
  }

  document.querySelectorAll('input[name="species"]').forEach(function (radio) {
    radio.addEventListener("change", function () {
      relabel(); clearNotice(); hop($("card-" + radio.value));
    });
  });
  $("name").addEventListener("input", relabel);

  $("form").addEventListener("submit", function (ev) {
    ev.preventDefault();
    var btn = $("submit"), chosen = species(), name = $("name").value;
    clearNotice();
    busy(btn, "Creating…");
    api("/api/companion/create", { species: chosen, name: name }).then(function (r) {
      if (!r.ok) { idle(btn); notice(errorHtml(r)); $("name").focus(); return; }
      btn.textContent = "Welcome, " + name.trim();
      hop($("card-" + chosen));
      var quick = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
      setTimeout(function () { location.href = "onboarding.html"; }, quick ? 0 : 900);
    });
  });

  // Only a logged-in student without a companion stays on this page.
  guard("companion").then(relabel);
})();
