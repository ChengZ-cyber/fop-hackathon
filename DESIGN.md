---
name: StudyPal
description: A study-companion game where every logged session is pencilled onto a painted doorframe and the companion grows beside it.
colors:
  frame: "#1F5E4A"
  frame-dark: "#174A3A"
  frame-light: "#2B7560"
  frame-text-muted: "#CFE3DA"
  wall: "#FBFAF6"
  wall-line: "#E6E1D4"
  paper: "#FFFFFF"
  ink: "#23262B"
  ink-soft: "#55585C"
  pencil: "#F2C230"
  pencil-hover: "#F6CF55"
  brick: "#B8361F"
  brick-wash: "#FBE9E4"
  brick-ink: "#7A2113"
  offline-wash: "#FFF6D6"
  ochre: "#D9902B"
typography:
  display:
    fontFamily: "Bricolage Grotesque, Segoe UI, system-ui, sans-serif"
    fontSize: "clamp(48px, 5vw, 76px)"
    fontWeight: 800
    lineHeight: 0.95
    letterSpacing: "-0.035em"
  figure:
    fontFamily: "Bricolage Grotesque, Segoe UI, system-ui, sans-serif"
    fontSize: "clamp(40px, min(4.2vw, 7.4vh), 72px)"
    fontWeight: 800
    lineHeight: 1
    letterSpacing: "-0.03em"
  headline:
    fontFamily: "Bricolage Grotesque, Segoe UI, system-ui, sans-serif"
    fontSize: "clamp(40px, 4vw, 64px)"
    fontWeight: 800
    lineHeight: 1
    letterSpacing: "-0.03em"
  title:
    fontFamily: "Bricolage Grotesque, Segoe UI, system-ui, sans-serif"
    fontSize: "22px"
    fontWeight: 800
    lineHeight: 1.15
  body:
    fontFamily: "Bricolage Grotesque, Segoe UI, system-ui, sans-serif"
    fontSize: "18px"
    fontWeight: 400
    lineHeight: 1.45
    fontFeature: "tnum"
  reading:
    fontFamily: "Bricolage Grotesque, Segoe UI, system-ui, sans-serif"
    fontSize: "clamp(19px, 1.45vw, 23px)"
    fontWeight: 400
    lineHeight: 1.62
  label:
    fontFamily: "Bricolage Grotesque, Segoe UI, system-ui, sans-serif"
    fontSize: "17px"
    fontWeight: 600
    lineHeight: 1.3
  pencil-mark:
    fontFamily: "Kalam, Ink Free, Segoe Print, cursive"
    fontSize: "clamp(21px, 1.9vw, 27px)"
    fontWeight: 700
    lineHeight: 1
  tab:
    fontFamily: "Bricolage Grotesque, Segoe UI, system-ui, sans-serif"
    fontSize: "clamp(24px, 2vw, 30px)"
    fontWeight: 800
    letterSpacing: "-0.02em"
  price:
    fontFamily: "Bricolage Grotesque, Segoe UI, system-ui, sans-serif"
    fontSize: "clamp(30px, 2.5vw, 40px)"
    fontWeight: 800
    lineHeight: 1
    letterSpacing: "-0.02em"
  mono:
    fontFamily: "Consolas, Cascadia Mono, Menlo, monospace"
    fontSize: "clamp(17px, 1.3vw, 21px)"
    fontWeight: 400
    lineHeight: 1.5
rounded:
  tick: "3px"
  gauge: "4px"
  base: "6px"
  bubble: "14px"
  pill: "999px"
spacing:
  xs: "4px"
  sm: "8px"
  md: "12px"
  lg: "16px"
  xl: "20px"
  rule: "5px"
components:
  button-primary:
    backgroundColor: "{colors.pencil}"
    textColor: "{colors.ink}"
    typography: "{typography.title}"
    rounded: "{rounded.base}"
    padding: "0 26px"
    height: "56px"
  button-primary-hover:
    backgroundColor: "{colors.pencil-hover}"
  button-secondary:
    backgroundColor: "transparent"
    textColor: "{colors.frame}"
    rounded: "{rounded.base}"
    padding: "0 26px"
    height: "48px"
  button-disabled:
    backgroundColor: "{colors.wall-line}"
    textColor: "{colors.ink-soft}"
  button-locked:
    backgroundColor: "transparent"
    textColor: "{colors.ink-soft}"
    rounded: "{rounded.base}"
    padding: "0 26px"
    height: "56px"
  input-field:
    backgroundColor: "{colors.paper}"
    textColor: "{colors.ink}"
    rounded: "{rounded.base}"
    padding: "0 16px"
    height: "56px"
  topbar:
    backgroundColor: "{colors.frame}"
    textColor: "{colors.wall}"
    height: "64px"
  coins-pill:
    backgroundColor: "{colors.pencil}"
    textColor: "{colors.ink}"
    rounded: "{rounded.pill}"
    height: "40px"
  notice-error:
    backgroundColor: "{colors.brick-wash}"
    textColor: "{colors.brick-ink}"
    rounded: "{rounded.base}"
    padding: "12px 16px"
  notice-offline:
    backgroundColor: "{colors.offline-wash}"
    textColor: "{colors.ink}"
    rounded: "{rounded.base}"
    padding: "12px 16px"
  offline-label:
    backgroundColor: "{colors.offline-wash}"
    textColor: "{colors.ink}"
    rounded: "{rounded.base}"
    padding: "3px 12px"
  chapter-slip:
    backgroundColor: "{colors.paper}"
    textColor: "{colors.ink}"
    typography: "{typography.pencil-mark}"
    rounded: "{rounded.base}"
    padding: "6px 16px 6px 14px"
  chapter-slip-current:
    backgroundColor: "{colors.pencil}"
    textColor: "{colors.ink}"
  chapter-slip-next:
    backgroundColor: "transparent"
    textColor: "{colors.ink-soft}"
  note-paper:
    backgroundColor: "{colors.paper}"
    textColor: "{colors.ink}"
    typography: "{typography.reading}"
    rounded: "{rounded.base}"
    padding: "clamp(36px, 6vh, 60px) clamp(32px, 4.4vw, 68px) clamp(32px, 5vh, 52px)"
  card-paper:
    backgroundColor: "{colors.paper}"
    textColor: "{colors.ink}"
    rounded: "{rounded.base}"
    padding: "16px"
  result-panel:
    backgroundColor: "{colors.paper}"
    textColor: "{colors.ink}"
    rounded: "{rounded.base}"
    padding: "12px 18px"
  tab:
    backgroundColor: "transparent"
    textColor: "{colors.ink-soft}"
    typography: "{typography.tab}"
    rounded: "{rounded.base}"
    padding: "8px 26px 10px"
  tab-selected:
    backgroundColor: "{colors.paper}"
    textColor: "{colors.ink}"
  item-card:
    backgroundColor: "{colors.paper}"
    textColor: "{colors.ink}"
    rounded: "{rounded.base}"
    padding: "clamp(12px, 1.2vw, 18px)"
  button-card:
    backgroundColor: "{colors.pencil}"
    textColor: "{colors.ink}"
    rounded: "{rounded.base}"
    padding: "0 clamp(18px, 1.8vw, 30px)"
    height: "50px"
  backpack-slot:
    backgroundColor: "{colors.paper}"
    textColor: "{colors.ink}"
    rounded: "{rounded.base}"
    padding: "14px 10px 12px"
  backpack-slot-empty:
    backgroundColor: "transparent"
    textColor: "{colors.ink-soft}"
    rounded: "{rounded.base}"
  report-strip:
    backgroundColor: "{colors.paper}"
    textColor: "{colors.ink}"
    typography: "{typography.mono}"
  report-stub:
    backgroundColor: "{colors.paper}"
    textColor: "{colors.ink-soft}"
    height: "clamp(150px, 30vh, 300px)"
  path-code:
    backgroundColor: "{colors.paper}"
    textColor: "{colors.ink}"
    rounded: "{rounded.base}"
    padding: "6px 10px"
---

# Design System: StudyPal

## Overview

**Creative North Star: "The Doorframe Growth Chart"**

StudyPal records a companion's growth the way a family records a child's height: dated pencil marks on a painted doorframe. The world is a room, not a dashboard. A gloss-green frame and lintel hold the structure, warm white wall paint is the ground everything sits on, graphite ink draws every rule and every letter, and a yellow pencil is the one tool that acts. The companion stands large on a single floor line beside its marks; the student's numbers sit on the desk side of the room as big ruled figures. Every page is the same room: the Shop is a tabbed counter of paper cards with the companion standing beside it on the floor, and the Weekly Report is a strip of paper fed down from a slot in the lintel to the floor.

Density is low and type is large because the room is projected. Every surface is legible from the back of a lecture hall at 1366x768 and 1920x1080: heavy 3-6px graphite strokes instead of faint borders, tabular numerals, no meaning carried by a subtle tint. Handwriting appears only where a person would have written on the wall or a slip: the dates and level labels beside marks, and the chapter, level and day pencilled on a note.

The world rejects the category default of a mascot inside a white card with a green progress bar, and the generic SaaS dashboard look in general.

**Key Characteristics:**
- Painted doorframe green owns the structure (top bar, frame); warm white wall is the work ground.
- Graphite ink for all text and rules, drawn heavy (3-6px).
- Pencil yellow is the single action and progress colour.
- Brick red appears only for errors.
- Handwritten Kalam only for pencil marks on the frame; Bricolage Grotesque for everything else.
- Square-ish corners (6px), flat surfaces, one floor line; only paper hung on the wall (slips, notes, the report printout) lifts off it.

## Colors

A painted-room palette: one saturated structural green, a warm off-white ground, near-black graphite, and a single bright pencil yellow, with brick held in reserve for errors.

### Primary
- **Doorframe Green** (frame): the painted wood. Fills the top bar and the doorframe on Home and Story. Also the text colour of secondary buttons, active buffs, and "chapter unlocked" lines. Used with **Shadow Green** (frame-dark) for the lintel's bottom edge and the frame's shaded right face, and **Gloss Green** (frame-light) for the frame's lit left edge; the three together paint the frame as a lit, rounded board.
- **Lintel Mist** (frame-text-muted): inactive nav and Logout text on the green bar; active items step up to wall white.

### Secondary
- **Pencil Yellow** (pencil): the act of marking. Primary buttons (including Buy on each shop card, Use on each backpack slot, and Print on the report), the XP fill, the coins pill, the current evolution stage caption, the current chapter slip on Story, the strip of tape holding the open note (at 85% opacity), the active-nav underline, new day-tape segments, text selection, and the focus halo. **Soft Pencil** (pencil-hover) is the primary button's hover only.

### Tertiary
- **Brick** (brick): errors only. Error notice border. Paired with **Brick Wash** (brick-wash) as the notice ground and **Fired Brick** (brick-ink) as the notice text, darkened so error text clears 4.5:1 when projected.

### Neutral
- **Wall Paint** (wall): page background and text on green.
- **Wall Seam** (wall-line): dividers between wall and desk, tape gridlines, disabled button fill, scrollbar track.
- **Paper** (paper): inputs, notices, the confirm and result panels, the XP bar trough, the speech bubble, chapter slips, and the open chapter note.
- **Graphite** (ink): all body text and every structural rule: floor line, figure rules, input and button strokes, mark lines.
- **Soft Graphite** (ink-soft): secondary text (units, remaining minutes, future marks, slip level/day lines, the next-chapter slip, the locked Next button, reset link).
- **Offline Wash** (offline-wash): ground of the dashed "AI is unavailable" notice on Home, the solid "AI offline · backup chapter" label on Story, and the solid "AI offline · advice is a backup tip" label in the report strip's head.

Doorframe Green also voices item effect lines on shop cards and backpack slots, and the "Active:" buffs line beside the companion. Shadow Green (frame-dark) is the slot in the lintel the report paper feeds out of.

### Illustration
- **Ochre** (ochre): the gold in drawn shop items (star candy, charm, lightning bolt, book star, gift-box lid). Drawn items are 64x64 SVG objects outlined in 3px graphite and filled with warm, muted object colours (ochre, a biscuit tan, a dusty pink, the frame greens). Ochre stands in for gold so that pencil yellow beside a Buy button still means only "action".

### Named Rules
**The One Pencil Rule.** Yellow means "this is the action", "this is progress", or "this is where you are" (current slip, current stage, active nav). The tape on the open note is the same mark: it holds the current chapter. Yellow is never decoration, never a background block, and never a second accent beside another bright colour.

**The Brick Is For Errors Rule.** Brick appears only on error notices. It never marks a button, a stat, or a decorative accent.

**The Painted Structure Rule.** Green is architecture (bar, frame) and the voice of secondary actions; it is not a fill for cards, slips, or panels.

**The Ochre Gold Rule.** Gold in a drawing is ochre, never pencil yellow. An illustration may not borrow the action colour.

## Typography

**Display Font:** Bricolage Grotesque, variable 200-800, self-hosted (with Segoe UI, system-ui)
**Pencil Font:** Kalam 700, self-hosted (with Ink Free, Segoe Print, cursive)
**Mono Font:** the system monospace stack Consolas (with Cascadia Mono, Menlo, monospace), not shipped

**Character:** Bricolage carries everything at weight 600-800, chunky and slightly quirky, tight-tracked at large sizes. Kalam is the hand of whoever held the pencil and appears only as marks on the wall. Monospace appears only where the backend's own plain text is shown as-is.

### Hierarchy
- **Display** (800, clamp 48-76px, 0.95, -0.035em): the companion's name on Home; the "Weekly Report" page title at clamp 44-68px.
- **Figure** (800, clamp 40-72px, 1, -0.03em): Day, streak, minutes; the Shop's "coins to spend" figure at clamp 48-80px. Units ride at 0.45em in Soft Graphite.
- **Tab** (800, clamp 24-30px, -0.02em): Shop and Backpack tabs; the backpack count rides at 0.62em, never below 15px.
- **Price** (800, clamp 30-40px, 1, -0.02em; 48px at 1600px+): the price on a shop card, with a 16px 700 "coins" unit in Soft Graphite.
- **Headline** (800, clamp 40-64px, 1, -0.03em): chapter title on the open note.
- **Title** (800, 22px; 27px at 1600px+): section heads ("Next mark", "Today"), button text (19px; 21px on the Story turner at 1600px+).
- **Body** (400-600, 18px, 1.45, tabular numerals): base UI text; log entries at 19px.
- **Reading** (400, clamp 19-23px, 1.62, max 62ch, paragraphs 0.85em apart): chapter prose on the open note only.
- **Label** (600-800, 15-17px; 20px at 1600px+): figure captions, field labels, remaining-minute counts, the 17px 800 offline label, the 700 level/day line on a slip.
- **Pencil Mark** (Kalam 700, clamp 21-27px, 1): dates and level labels beside Home marks; the chapter line on a slip ("Ch 3", "earlier", "next chapter") at clamp 22-28px; the level and day at the top right of the open note at clamp 24-32px; the "Printed on Day N" stamp at the head of the report strip at clamp 24-30px.
- **Mono** (400, clamp 17-21px, 1.5; 1.38 on screens under 800px tall, pre-wrap, tab-size 4): the weekly report body. The 700 15px (18px at 1600px+) mono path in the saved-file box uses the same stack.

### Named Rules
**The Pencil Only Writes On The Wall Rule.** Kalam is used solely for what a person would pencil on a doorframe, a taped slip, or a printout: chapter numbers, dates, and levels. Never for headings, buttons, prices, body copy, or labels.

**The Data Not Costume Rule.** Monospace is allowed only for text the backend produced and aligned with spaces (the report body) and for a file path. It is never a typewriter or terminal flavour on headings, labels, or UI.

**The Projector Floor Rule.** No visible text below 15px. Small desk text steps up at 1600px+ so a 1920x1080 projector reads the same as a laptop.

**The Tabular Numbers Rule.** All numerals render tabular so changing figures never jitter.

## Layout

Two-room split. Home is a 50/50 grid filling the viewport below the 64px bar: the wall (left) holds the doorframe at a fixed x, marks spanning frame-width + 36px, the companion standing on a 56px floor band, and the name top-right of the frame; the desk (right) is a single scrolling column of figures, next-mark row, today's log, input, and day row, gapped at clamp(14-28px). Story repeats the doorframe: a clamp(300-460px) wall column on the left (the same frame-x and frame-w clamps as Home) and a reader on the right whose note and turner cap at 880px (960px at 1600px+, centred). The floor line runs the full width under both. Chapter slips stand evenly up the frame from 146px above the bottom, stepping between 76px and 150px; when the chapters outnumber what fits at 76px, the wall shows a window around the current chapter with an "earlier" slip below and a "later" slip above, and the dashed next-chapter slip always sits on top.

Spacing follows a 4px step (4, 8, 12, 16, 20) with larger fluid paddings expressed as clamps tied to viewport width and height so both 1366x768 and 1920x1080 fill without scroll on Home. Under 900px both rooms stack: the Home wall becomes a 520px band above the desk, the Story wall a 420px band above the reader.

Shop is a counter and a side: the left column scrolls with tabs, notices, and a 3x2 grid of item cards (or a single row of backpack slots, one per capacity place); the right aside, clamp(340-540px), holds the coins figure, the companion's name and XP gauge, buffs, and the companion standing on the shared floor. At 1600px+ each card stacks vertically (drawn item on top, then name, effect, price) and backpack slots stand tall toward the floor (min(600px, 56vh)) with their content centred vertically; on short laptops (under 800px tall) the drawings shrink so both card rows stay above the floor. Under 900px the aside drops below as a 660px band with its own floor line and the grid goes to two columns; under 560px one.

Report is three columns: an intro column, clamp(290-430px), with the page title, one sentence, the Print button, and the saved-file box; the paper strip, clamp(600-840px), hanging from the lintel to 70px above the floor; and the companion on the floor at the right. Under 1200px the companion steps out; under 900px everything stacks and the strip hangs 80vh tall.

Under 640px the lintel wraps: brand and coins share the first row, the nav takes its own scrollable 46px row beneath.

**The One Floor Rule.** Everything that represents the companion's size (the large companion, the evolution strip) stands on a single horizontal ink line at one shared scale, so growth reads as height.

**The Even Slips Rule.** Story slips are navigation, so they sit at an even rhythm, never at true level heights, and never closer than 76px apart; overflow becomes "earlier" and "later" slips rather than tighter packing.

**The Companion Is In The Room Rule.** Every page that changes the companion (Home, Shop, Report) keeps it standing on the floor line beside the work, so a purchase, a used item, or a printed report lands on someone.

## Elevation & Depth

Flat by default. Depth comes from heavy ink strokes, the painted three-tone gradient on the frame, and tone steps between wall, paper, and floor band. Cast shadows belong only to paper hung on the wall: the chapter slips and the open note on Story, and the report strip and its blank stub on Report. Shop cards and backpack slots are panels and stay flat.

### Shadow Vocabulary
- **Slip lift** (`box-shadow: 0 3px 6px rgba(35,38,43,.12)`; hover `0 6px 12px rgba(35,38,43,.16)`): chapter slips. The dashed next-chapter slip has none.
- **Note lift** (`box-shadow: 0 14px 28px rgba(35,38,43,.14), 0 2px 4px rgba(35,38,43,.08)`): the open chapter note, cast from its tilted paper layer; the printed report strip.
- **Stub lift** (`box-shadow: 0 6px 12px rgba(35,38,43,.1)`): the blank ruled stub waiting under the lintel before printing.
- **Focus halo** (`outline: 3px solid ink; outline-offset: 3px; box-shadow: 0 0 0 7px pencil`): every focus-visible element.

### Named Rules
**The Flat Wall Rule.** Panels, cards, slots, buttons, inputs, and notices sit flat on the wall with a 3px ink stroke. Only paper hung on the wall (a taped slip or note, or the report printout) earns a shadow.

## Shapes

Square-ish and drawn. The base corner is 6px on buttons, inputs, notices, panels, the offline label, chapter slips, and the note paper; gauges (XP bar, day tape) use 4px; mark lines and small caption highlights use 3px. Only two shapes are rounder: the coins pill (999px), and the speech bubble (14px) with a clip-path tail drawn as an ink triangle under a paper triangle.

Paper on the Story wall is set slightly askew: slips carry fixed tilts cycling -2, 1.5, -1, 2, -1.5, 1 degrees and straighten when hovered or current; the note paper sits at -0.6deg and its tape strip at 2deg. The tilt is always on the paper, never on reading text.

Strokes are the form language: 3px for controls and panels, 4px for the evolution-strip floor, 5px for figure rules, marks, and the rule under the Shop tabs, 6px for the floor line and lintel edge. Dashed strokes mean "not yet": future marks, the next-chapter slip and its mark line, the locked Next button, and empty backpack slots. The Home AI-fallback notice is also dashed; the Story and Report offline labels are solid so they cannot be mistaken for a "not yet" slip. The one dashed line that is not "not yet" is the 3px perforation under the report strip's head: it belongs to the printer paper.

The report printout has the only non-rectangular paper edge: its foot is torn in a zig-zag drawn as one repeating 16x12px SVG tile (paper teeth with a continuous 3px ink line), so the stroke never breaks between teeth. Its top has no border; it disappears under the lintel slot, a 10px frame-dark bar with 4px lower corners that overhangs the strip by 14px each side.

Shop tabs are the only shape with corners on one side: 6px top corners, no bottom border, so the selected tab joins the paper below the 5px rule.

## Components

### Buttons
Tactile, chunky, ink-outlined.
- **Shape:** 6px corners, 3px ink border, 56px tall (64px for the log row at 1600px+).
- **Primary:** pencil yellow fill, ink text, 800 weight 19px, 0 26px padding. One per region; a shop card or backpack slot is its own region, so each carries one Buy or Use at 50px tall (56px at 1600px+, the projector button height). Buy is never disabled ahead of time: whether the student can afford it is the backend's answer, shown as an error notice.
- **Hover / Active:** soft pencil on hover; presses down 2px on active (0.15s ease-out).
- **Secondary:** transparent with a 3px frame-green border and green text, 48px tall; pale green tint on hover. Used for Next Day and the previous-chapter button.
- **Quiet:** transparent, underlined text, 48px; Cancel.
- **Loading / Disabled:** wall-seam fill, grey border, soft graphite text, progress cursor, and a 18px spinning ring inline.
- **Locked:** the Next button when no later chapter exists. Transparent, 3px dashed grey (#8C8A84) border, soft graphite text, not-allowed cursor, and it says what unlocks it ("Chapter 5 · unlocks at Lv 6"). A hidden Previous keeps its space so Next never jumps.

### Inputs / Fields
- **Style:** paper fill, 3px ink stroke, 6px corners, 56px tall, 19px text; placeholder in mid grey.
- **Focus:** the global focus halo (ink outline plus pencil ring).
- **Labels:** 15px 800 stacked above in the confirm form; the main sentence input uses a visually hidden label.

### Notices
- **Default:** paper, 3px ink stroke, 6px corners, 17px text, exception name in bold.
- **Error:** brick border, brick wash, fired-brick text. Shows `ExceptionName: message`.
- **Offline (AI fallback):** on Home, a dashed ink border on offline wash, leading with bold "AI is unavailable right now". On Story, a solid label in the note head: 3px ink stroke, 6px corners, offline wash, 17px 800 "AI offline · backup chapter". The report strip's head carries the same label: "AI offline · advice is a backup tip".
- **Inline action:** a notice may end in an underlined 800 frame-green text button (for example, a link across to the Backpack tab).

### Result Panel
Shared by Home and Shop: paper, 3px ink stroke, 6px corners, 12px 18px padding, laid out as a wrapping row. A big 800 gain line (clamp 26-38px), an evolution line with the new stage on a 3px-corner pencil highlight, and a full-width frame-green "chapter unlocked" line.

### Navigation
Painted lintel: 64px frame-green bar with a 6px frame-dark bottom edge. Brand at 800 25px. Nav links 600 18px in lintel mist; active link goes wall white with a 5px pencil underline that sits on the lintel edge. Coins pill (pencil, ink 800 20px, a drawn 24px coin) and Logout at the right. Under 640px it wraps to two rows (brand 22px, coins 36px tall, nav links 17px in a scrollable row).

### Tabs (Shop)
Plain underlined tabs on a 5px ink rule. Idle tabs are transparent with soft graphite text and lift to ink on hover. The selected tab is paper with a 3px ink stroke on three sides and 6px top corners, dropping 5px to sit over the rule so it joins the panel. Arrow-key roving focus; the focus ring is drawn inside the tab. The Backpack tab carries its fill count ("3 / 5").
- **Count re-pencil (signature):** when an item lands in the backpack, the count bumps (0.7s spring, up to 1.35x and -4deg) and a fresh 5px ink mark draws in under it (0.8s ease-out, 0.15s late), the same pencil-in as a Home doorframe mark.

### Item Cards (Shop)
Paper, 3px ink stroke, 6px corners, flat, padding clamp 12-18px. A drawn item (clamp 60-80px; 116px at 1600px+) beside the 800 name, a 700 17px effect line in frame green, and a 15px kind line ("Food" or "Toy") in soft graphite. The foot pairs the Price figure with its "coins" unit against the yellow Buy. At 1600px+ the card stacks vertically.

### Backpack Slots (Shop)
One slot per capacity place in a single row. A filled slot is a paper card centred around its drawing (clamp 58-88px), name, effect, kind, and a full-width Use at the foot. At 1600px+ the slot stands min(600px, 56vh) tall and centres its content as one group: 170px drawing, 30px name, effect and kind, then Use 26px below the text. An empty slot is a dashed grey (#A9A79F) outline on the wall reading "Empty slot" (17px; 22px at 1600px+). A just-bought item drops into its slot (0.6s spring, from 18px up and -3deg).

### Companion Aside
The companion stands on the floor beside the work at a 0.64 base scale and hops (0.5s ease-out squash) when fed, bought for, or when a report prints; it grows on evolution with the Home spring. Its speech bubble writes in (0.4s, from 8px left) and is re-placed above the companion's head after a resize, repeating the last line said. It never covers the name, XP gauge, or buffs: if its top would come within 8px of them, it hides.

### Report Printout (Report)
A strip of paper fed out of the lintel slot and hanging down the wall to 70px above the floor: paper, 3px ink sides, no top border, note lift, torn zig-zag foot. Its head is the Kalam "Printed on Day N" stamp and, when AI fell back, the offline label, above a 3px dashed perforation. The body is the backend's plain text in Mono, pre-wrapped, scrolling inside the strip; while more text remains below, a 56px paper fade covers the last lines.
- **Blank stub:** before printing, a ruled paper stub (wall-seam rules every 33px, stub lift, the same torn foot) hangs clamp 150-300px under the slot, labelled "Nothing printed yet" at 16px 700 soft graphite.
- **Working:** while the backend writes, the stub shivers (2px vertical, 0.18s linear, looping).
- **Feed:** the strip reveals top to bottom from the slot (clip-path, 1.6s ease-out), then rolls its text to the end so the advice is in view.
- **Pull:** printing again pulls the strip back up into the slot (clip-path, 0.35s ease-in) before the stub returns and the new strip feeds.

### Saved-File Box (Report)
Under the Print button: a 17px 600 "Saved to" line above the file path in a paper box (3px ink stroke, 6px corners, 6px 10px padding), set in 700 15px Mono and wrapping anywhere.

### Cards / Containers
- **Corner Style:** 6px.
- **Background:** paper on the wall.
- **Shadow Strategy:** none (Flat Wall Rule).
- **Border:** 3px ink.
- **Internal Padding:** 12-18px.

### Doorframe Marks (signature)
A five-pixel ink line spanning the frame plus 36px, with a Kalam label to its right (date and level). Future marks are dashed at 50% opacity in soft graphite. A fresh mark draws in left-to-right (clip-path, 0.8s ease-out) and its label writes in after 0.55s.

### Chapter Slips (Story)
The Story index is the doorframe again: each unlocked chapter has its level mark, with a small paper slip taped over the line's end (overlapping it by 6px). Each slip is a real button: paper, 3px ink stroke, 6px corners, slip lift, a Kalam "Ch N" over a 700 "Lv N · Day D" line in soft graphite.
- **Tilt:** fixed per position (-2 to 2deg); hover straightens it and slides it 4px right (0.25s ease-out).
- **Current:** pencil yellow fill, level line in ink, straight, 6px right; `aria-current`.
- **Next chapter:** dashed transparent slip, no shadow, soft graphite, not clickable, over a dashed 50% mark line; says "unlocks at Lv N".
- **Earlier / Later:** when the wall is full, a slip labelled "earlier" or "later" with the chapter range it hides ("Ch 1–4"); clicking it opens the nearest hidden chapter.
- **Re-pencil:** on every switch the current slip's mark line draws in again (clip-path, 0.7s ease-out).

### Open Note (Story)
The chosen chapter as a paper note taped to the wall. Only the paper tilts: it is a `::before` layer (paper, 3px ink stroke, 6px corners, note lift) rotated -0.6deg behind level text. A 170x42px strip of pencil tape at 85% opacity, turned 2deg, crosses the top edge. Head: headline title left, Kalam level and day right, optional offline label below; body at the reading size and 62ch measure.
- **Swap:** choosing another chapter pulls the old note off (0.22s ease-in, drifting 28px left, 10px down, turning -3deg, fading) and presses the new one on (0.5s ease-out from 48px left, -2deg, 96% scale), starting from roughly the height of the slip that was clicked (offset clamped -40 to 24px). Arrow keys and the turner buttons use the same swap.

### Figures
Three equal columns, each under a 5px ink rule, huge 800-weight number with the caption below.

### Gauges: XP bar and Day tape
Paper trough, 3px ink stroke, 4px corners. XP fill is pencil with a 3px ink right edge, growing over 1s. The day tape is a fixed 240-minute capacity divided into eighths by wall-seam gridlines; logged segments are frame green, the new one pencil yellow and drawn in.

### Evolution Strip
Three stages at one shared scale on a 4px ink floor; locked stages at 32% opacity greyscale; current stage caption on pencil. On evolving, the new stage pops (spring) and its caption flashes ink-on-pencil.


## Do's and Don'ts

### Do:
- **Do** give every control and panel a 3px graphite stroke on paper, at 6px corners.
- **Do** keep one pencil-yellow primary action per region; secondary actions are frame-green outlines.
- **Do** write dates and level labels in Kalam beside a 5px ink mark; everything else in Bricolage Grotesque.
- **Do** stand every size-bearing picture of the companion on one ink floor line at a shared scale.
- **Do** say AI fallback in words on offline wash ("AI is unavailable right now" on Home, "AI offline · backup chapter" on Story), and show errors as `ExceptionName: message` on brick wash.
- **Do** tilt only the paper of a taped note or slip; keep reading text level.
- **Do** scale desk text up at 1600px+ and keep all text at or above 15px.
- **Do** respect reduced motion: every animation and transition collapses to 1ms and plays once.
- **Do** draw shop items as ink-outlined SVG objects with ochre for gold.
- **Do** mark empty capacity with a dashed outline that says what it is ("Empty slot").
- **Do** show backend plain text in the mono stack exactly as written, inside paper.

### Don't:
- **Don't** put the companion inside a white card with a green progress bar.
- **Don't** build a generic SaaS dashboard of tinted stat cards.
- **Don't** use brick red for anything but errors.
- **Don't** use Kalam for headings, buttons, or body text.
- **Don't** add drop shadows to panels, cards, slots, buttons, or notices; only taped slips, the open note, and the report printout cast one.
- **Don't** pre-disable Buy or any action on a rule the backend owns; let its exception be the feedback.
- **Don't** use pencil yellow inside an illustration.
- **Don't** use monospace for anything but backend text and file paths.
- **Don't** carry meaning in a subtle tint; projected contrast must hold.
- **Don't** load fonts or images from the network; fonts ship as local woff2 files.
