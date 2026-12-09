// Feedback after logging study, and the rest reminder (features F2 + F3).
// Owner: Yunxian. Task: docs/phase3-yunxian.md (Y2). Hooks: docs/phase3-plan.md section 5.
// Listen for the "studypal:logged" and "studypal:status" events on document.
// Draw the rest reminder inside #rest-slot.
// Only edit this file and css/feedback.css; home.html and home.js belong to Cheng.

(function () {
  // F3: show the rest note when the student studied enough, clear it otherwise
  document.addEventListener("studypal:status", function (ev) {
    var st = ev.detail.status;
    var needsRest = st.needsRest || false;      // field may not exist yet (before C1)
    var slot = document.getElementById("rest-slot");
    var tape = document.getElementById("tape");

    if (needsRest) {
      // build the note with createElement (never inject API text as HTML)
      var note = document.createElement("div");
      note.className = "rest-note";

      var strong = document.createElement("strong");
      strong.textContent = st.companion.name;

      var line = document.createElement("p");
      line.textContent = st.restLine || "";

      var small = document.createElement("small");
      small.textContent = "You've studied " + st.restMinutes + "+ minutes today. A short break helps it stick.";

      note.appendChild(strong);
      note.appendChild(line);
      note.appendChild(small);
      slot.innerHTML = "";                 // clear the old note first
      slot.appendChild(note);
      tape.classList.add("rest");
    } else {
      slot.innerHTML = "";
      tape.classList.remove("rest");
    }
  });

  document.addEventListener("studypal:logged", function (ev) {
    var r = ev.detail.result;
    var entry = ev.detail.entry;

    // F2a: animate the XP bar from the old width to the new one
    var before = ev.detail.before;
    var status = ev.detail.status;
    var xpEl = document.getElementById("xpfill");

    if (xpEl && before && status && before.companion && status.companion) {
      var oldW = widthPercent(before.companion);
      var newW = widthPercent(status.companion);

      // reduced motion: show the final width at once, skip all animation
      if (window.matchMedia("(prefers-reduced-motion: reduce)").matches) {
        xpEl.style.transition = "none";
        xpEl.style.width = newW + "%";
      } else {
        // act 1: snap to the old width, then animate (to full on level up)
        xpEl.style.transition = "none";
        xpEl.style.width = oldW + "%";
        void xpEl.offsetWidth;                    // force reflow so the jump is applied
        xpEl.style.transition = "width 0.6s ease-out";
        xpEl.style.width = r.leveledUp ? "100%" : newW + "%";

        // act 2+3 (level up only): when the fill animation ends, jump to 0 and fill again
        if (r.leveledUp) {
          xpEl.addEventListener("transitionend", function onEnd() {
            xpEl.removeEventListener("transitionend", onEnd);   // run only once
            xpEl.style.transition = "none";
            xpEl.style.width = "0%";
            void xpEl.offsetWidth;
            xpEl.style.transition = "width 0.6s ease-out";
            xpEl.style.width = newW + "%";
          });
        }
      }
    }

    // F2c: count the coin number up from the old value to the new one
    var coinsEl = document.getElementById("coins");
    if (coinsEl && before && status) {
      countUp(coinsEl, before.coins, status.coins, 600);
    }

    // F2b: float "+N XP" above the right end of the XP bar
    var reducedMotion = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
    if (r.xpEarned > 0 && !reducedMotion) {
      // not created at all when reduced motion is on (animationend would never fire)
      var host = xpEl.parentNode.parentNode;           // the element wrapping .xpbar
      if (host) {
        host.classList.add("xp-float-host");           // CSS turns it into the anchor
        var float = document.createElement("div");
        float.className = "xp-float";
        float.textContent = "+" + r.xpEarned + " XP";
        host.appendChild(float);
        // remove itself when the CSS animation finishes
        float.addEventListener("animationend", function () {
          float.remove();
        });
      }
    }

    // F2d: XP breakdown line (only when Jiahao's J1 + Cheng's C1 have shipped the field)
    if (r.breakdown) {
      var b = r.breakdown;
      // spec format: "60 min → 12 base × 1.2 happy × ... = 19 XP"
      var parts = [b.baseXp + " base"];        

      // a part only shows when its multiplier is not 1.0
      if (b.mood !== 1.0) {
        parts.push(b.mood + " " + entry.mood.toLowerCase());
      }
      if (b.species !== 1.0) {
        parts.push(b.species + " " + speciesName(ev.detail.status));
      }
      if (b.streak !== 1.0) {
        parts.push(b.streak + " streak");
      }
      if (b.buff !== 1.0) {
        parts.push(b.buff + " boost");
      }

      var p = document.createElement("p");
      p.className = "breakdown";
      p.textContent = entry.minutes + " min → " + parts.join(" × ") + " = " + r.xpEarned + " XP";
      var result = document.querySelector("#result");
      if (result) {
        result.appendChild(p);
      }
    }
  });

  // CAPYBARA -> "capybara bonus", FROG -> "frog bonus" ... (data comes from the API)
  function speciesName(status) {
    if (status.companion && status.companion.species) {
      return status.companion.species.toLowerCase() + " bonus";
    }
    return "species";
  }

  // Animate a number from "from" to "to" over about 600ms using requestAnimationFrame
  function countUp(el, from, to, duration) {
    // users who turned animations off see the final number instantly
    if (window.matchMedia("(prefers-reduced-motion: reduce)").matches) {
      el.textContent = to;
      return;
    }
    if (from === to) {
      el.textContent = to;
      return;
    }
    var start = null;
    function frame(now) {
      if (start === null) {
        start = now;
      }
      var progress = (now - start) / duration;     // 0 -> 1 over the duration
      if (progress >= 1) {
        el.textContent = to;                        // always land exactly on the target
        return;
      }
      var value = Math.round(from + (to - from) * progress);
      el.textContent = value;
      requestAnimationFrame(frame);                 // ask for the next frame
    }
    requestAnimationFrame(frame);
  }

  // XP inside the current level as a percentage of the level (data from the API)
  function widthPercent(companion) {
    var into = companion.xpIntoLevel;
    var total = companion.xpIntoLevel + companion.xpToNext;
    if (total <= 0) {
      return 0;
    }
    return Math.round(into / total * 100);
  }
})();
