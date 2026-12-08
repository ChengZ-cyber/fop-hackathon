// Feedback after logging study, and the rest reminder (features F2 + F3).
// Owner: Yunxian. Task: docs/phase3-yunxian.md (Y2). Hooks: docs/phase3-plan.md section 5.
// Listen for the "studypal:logged" and "studypal:status" events on document.
// Draw the rest reminder inside #rest-slot.
// Only edit this file and css/feedback.css; home.html and home.js belong to Cheng.

(function () {
  // Print the hook data to the browser console: proves the events reach this file.
  document.addEventListener("studypal:status", function (ev) {
    var st = ev.detail.status;
    var needsRest = st.needsRest || false;      // field may not exist yet (before C1)
    var slot = document.getElementById("rest-slot");
    var tape = document.getElementById("tape");

    if (needsRest) {
      slot.innerHTML = "<div class=\"rest-note\">"
        + "<strong>" + st.companion.name + "</strong>"
        + "<p>" + (st.restLine || "") + "</p>"
        + "<small>You've studied " + (st.restMinutes || 200) + "+ minutes today."
        + " A short break helps it stick.</small>"
        + "</div>";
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

      // snap back to the old width without animation
      xpEl.style.transition = "none";
      xpEl.style.width = oldW + "%";
      void xpEl.offsetWidth;                  // force reflow so the jump is applied
      // animate to the new width
      xpEl.style.transition = "width 0.6s ease-out";
      xpEl.style.width = newW + "%";
    }

    // F2c: count the coin number up from the old value to the new one
    var coinsEl = document.getElementById("coins");
    if (coinsEl && before && status) {
      countUp(coinsEl, before.coins, status.coins, 600);
    }

    // F2b: float "+N XP" next to the XP bar, then remove it after the animation
    if (r.xpEarned > 0) {
      var float = document.createElement("div");
      float.className = "xp-float";
      float.textContent = "+" + r.xpEarned + " XP";
      xpEl.parentNode.appendChild(float);
      // remove itself when the CSS animation finishes
      float.addEventListener("animationend", function () {
        float.remove();
      });
    }

    // F2d: XP breakdown line (only when Jiahao's J1 + Cheng's C1 have shipped the field)
    if (r.breakdown) {
      var b = r.breakdown;
      var parts = [entry.minutes + " min", b.baseXp + " base"];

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
      parts.push("= " + r.xpEarned + " XP");

      var p = document.createElement("p");
      p.className = "breakdown";
      p.textContent = parts.join(" × ");
      var result = document.querySelector("#result");
      if (result) {
        result.appendChild(p);
      }
    }
  });

  // CAT -> "cat bonus", DRAGON -> "dragon bonus" (data comes from the API)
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
