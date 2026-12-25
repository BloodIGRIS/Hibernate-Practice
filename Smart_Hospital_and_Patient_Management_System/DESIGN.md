---
name: OneVistaCare (OVC)
description: One Platform. Complete Care.
colors:
  pine-900: "#0e3128"
  pine-800: "#114234"
  pine-700: "#14513f"
  pine-600: "#1b6650"
  pine-50: "#eaf4ee"
  vermilion-700: "#a72d1e"
  vermilion-600: "#c63d2b"
  chart-paper: "#f1f4ef"
  surface: "#ffffff"
  surface-2: "#f7f9f6"
  ink: "#11211d"
  ink-2: "#2e423b"
  muted: "#566a63"
  faint: "#64766f"
  line: "#dce4dd"
  positive: "#0d6b46"
  attention: "#8a5200"
  danger: "#b3261e"
  info: "#1d5b79"
typography:
  hero:
    fontFamily: "Red Hat Display, Segoe UI Variable Display, Segoe UI, system-ui, sans-serif"
    fontSize: "34px"
    fontWeight: 700
    lineHeight: 1.12
    letterSpacing: "-0.024em"
  display:
    fontFamily: "Red Hat Display, Segoe UI Variable Display, Segoe UI, system-ui, sans-serif"
    fontSize: "30px"
    fontWeight: 700
    lineHeight: 1.15
    letterSpacing: "-0.025em"
  title:
    fontFamily: "Red Hat Display, Segoe UI Variable Display, Segoe UI, system-ui, sans-serif"
    fontSize: "20px"
    fontWeight: 600
    lineHeight: 1.25
    letterSpacing: "-0.015em"
  card-title:
    fontFamily: "Red Hat Display, Segoe UI Variable Display, Segoe UI, system-ui, sans-serif"
    fontSize: "15.5px"
    fontWeight: 600
    lineHeight: 1.3
    letterSpacing: "-0.01em"
  body:
    fontFamily: "Red Hat Text, Segoe UI Variable Text, Segoe UI, system-ui, sans-serif"
    fontSize: "14px"
    fontWeight: 400
    lineHeight: 1.5
  ui:
    fontFamily: "Red Hat Text, Segoe UI Variable Text, Segoe UI, system-ui, sans-serif"
    fontSize: "13.5px"
    fontWeight: 600
    lineHeight: 1.25
  label:
    fontFamily: "Red Hat Text, Segoe UI Variable Text, Segoe UI, system-ui, sans-serif"
    fontSize: "12.5px"
    fontWeight: 600
    lineHeight: 1.35
    letterSpacing: "0.003em"
  micro:
    fontFamily: "Red Hat Text, Segoe UI Variable Text, Segoe UI, system-ui, sans-serif"
    fontSize: "10.5px"
    fontWeight: 700
    lineHeight: 1.2
    letterSpacing: "0.12em"
  mono:
    fontFamily: "ui-monospace, Cascadia Mono, SFMono-Regular, Consolas, Menlo, monospace"
    fontSize: "12px"
    fontWeight: 600
    lineHeight: 1.4
rounded:
  default: "14px"
  sm: "9px"
  xs: "7px"
  pill: "999px"
spacing:
  xs: "6px"
  sm: "10px"
  md: "14px"
  lg: "18px"
  xl: "24px"
  gutter: "28px"
components:
  button-primary:
    backgroundColor: "{colors.pine-700}"
    textColor: "{colors.surface}"
    typography: "{typography.ui}"
    rounded: "{rounded.sm}"
    padding: "9px 15px"
  button-primary-hover:
    backgroundColor: "{colors.pine-800}"
    textColor: "{colors.surface}"
  button-outline:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.ink-2}"
    typography: "{typography.ui}"
    rounded: "{rounded.sm}"
    padding: "9px 15px"
  button-ghost:
    backgroundColor: "transparent"
    textColor: "{colors.ink-2}"
    typography: "{typography.ui}"
    rounded: "{rounded.sm}"
    padding: "9px 15px"
  button-danger:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.danger}"
    typography: "{typography.ui}"
    rounded: "{rounded.sm}"
    padding: "9px 15px"
  input:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.ink}"
    typography: "{typography.body}"
    rounded: "{rounded.sm}"
    padding: "9px 12px"
    height: "40px"
  card:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.ink}"
    rounded: "{rounded.default}"
    padding: "18px 20px"
  badge:
    backgroundColor: "{colors.pine-50}"
    textColor: "{colors.pine-700}"
    typography: "{typography.label}"
    rounded: "{rounded.pill}"
    padding: "3px 9px 3px 8px"
  stat-plate:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.ink}"
    rounded: "{rounded.default}"
    padding: "18px 18px 17px"
  quick-action:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.ink}"
    rounded: "{rounded.default}"
    padding: "13px 14px"
  nav-link:
    backgroundColor: "transparent"
    textColor: "#c9dad2"
    rounded: "{rounded.sm}"
    padding: "9px 12px"
  nav-link-active:
    backgroundColor: "rgba(255, 255, 255, .1)"
    textColor: "{colors.surface}"
---

# Design System: OneVistaCare (OVC)

## Overview

**Creative North Star: "The Case Sheet"**

OneVistaCare is the staff workspace for a hospital's daily patient flow, and its visual world is the OPD case sheet and prescription pad: a cool chart-paper ground, crisp white sheets with hairline ruling, deep pine ink for the record, and one vermilion margin rule that marks where every record begins. Every screen — sign-in, dashboard, patient record, prescription, invoice, printable sheet — behaves like a well-kept clinical record: legible at a glance and quick to write on.

The system refuses both defaults available to hospital software: the generic blue SaaS dashboard and the old project-demo look. There is no navy-and-cyan gradient, no glassmorphism, no decorative illustration, no technology commentary. Structure comes from paper logic — sheet, header rule, hairline table, stamped status pill, stamped code — not from ornament. The identity is authored in-house: the OVC monogram, an open ring arc closed by a vermilion check on a warm paper tile, and the wordmark with the line "OVC · Staff workspace".

Colour is restrained on purpose. Pine carries authority and action; vermilion is a positional mark, never a mood wash; status colours are stamped tints that tell staff what is scheduled, completed, pending, cancelled, paid or overdue before they read a word. Headings and figures are set in Red Hat Display; every control, table cell and label is Red Hat Text; codes staff quote aloud (invoice numbers, prescription codes, demo credentials) are set in monospace.

**Key Characteristics:**
- Cool chart-paper ground with white hairline sheets; no cream, no gradients on surfaces.
- Deep pine (#0e3128 sidebar, #14513f primary) with one vermilion margin rule (#c63d2b) reserved for record heads.
- Red Hat Display for headings and tabular figures, Red Hat Text for interface, monospace for quoted codes.
- Hairline tables, stamped status pills with a leading dot, mono code chips, equal KPI plates.
- Calm clinical density: 13–14px working text, 18px section rhythm, 40px controls, keyboard-visible focus.

## Colors

A pine-ink and chart-paper palette with a single vermilion positional accent and five muted status families.

### Primary

- **Pine 900** (#0e3128): Ground of the fixed sidebar, the sign-in brand plate and the print monogram tile; the darkest ink in the product.
- **Pine 800** (#114234): Primary button hover and the upper stop of the brand-plate gradient.
- **Pine 700** (#14513f): Primary actions, links, table row-action text, print letterhead rule and brandline; the default interactive ink.
- **Pine 600** (#1b6650): Focus outline on the page, input focus border, selected-option border and the first chart series.
- **Pine 50** (#eaf4ee): Tint for selected options, icon tiles, follow-up chips, avatar pills and informational table cells.

### Secondary

- **Vermilion 600** (#c63d2b): The margin rule — card heads, the active sidebar item, the open medical record, the quick-actions strip title, the prescription sheet edge on screen and on paper, and the 28×3 tick above the sign-in and error headings.
- **Vermilion 700** (#a72d1e): Vermilion as text only — the error-page code, the "Prescription" document kind on the print sheet, and error emphasis.

### Neutral

- **Chart paper** (#f1f4ef): The page ground on every signed-in screen and the sign-in backdrop (with two soft radial tints, pale mint and pale warm).
- **Surface** (#ffffff): Cards, stat plates, quick-action tiles, table rows, topbar and the sign-in sheet.
- **Surface 2** (#f7f9f6): Inset panels, alternate rows and the dashed demo-account slip.
- **Ink** (#11211d): Headings, card titles, KPI figures, selected inputs and the table's emphasis column.
- **Ink 2** (#2e423b): Table cells, button labels, body copy inside sheets and field labels.
- **Muted** (#566a63): Card subtitles, stat labels, helper copy, chart axis ticks and footer text.
- **Faint** (#64766f): Placeholders and micro-labels on white or surface-2 only — never body text on chart paper.
- **Line** (#dce4dd): Hairline borders on cards, controls, tables and dividers; `#e9eee9` is the softer inner divider and `#c5d2c8` the strong edge on inputs and sheets.

### Status

- **Positive** (#0d6b46 on #e3f3ea): Completed visits, paid invoices, active accounts.
- **Attention** (#8a5200 on #fbf0d9): Pending, partially paid or due states.
- **Danger** (#b3261e on #fbeae8): Cancelled visits, unpaid balances, destructive actions and validation errors.
- **Info** (#1d5b79 on #e4f0f6): Scheduled visits and informational states.
- **Neutral status** (#4a5c55 on #edf1ec): Inactive or archived records and the generic "teal" pine badge uses pine-50/pine-700.

### Named Rules

**The Vermilion Margin Rule.** Vermilion 600 is a positional mark at the start of a record and nowhere else: a 3px left rule on a card head, the active sidebar item or the open medical record; a 4px binding edge on the prescription sheet; a 5px binding edge on the sign-in brand plate; a 28×3 tick above a sheet heading; a 3×14 tick beside "Quick actions". It never becomes a border on a tagline card, a total box, a selectable mode card, an alert, or a full-width top stripe.

**The Pine-Is-Action Rule.** Every primary button, text link and active affordance is pine; vermilion is never used for a button background, link or selected state.

**The Stamped-Status Rule.** Status is always a pill with a leading 5px dot in `currentColor` on its tinted background, and the same hue means the same thing on every screen — lists, dashboard, reports and print.

## Typography

**Display / Body / Label-Mono Fonts:** Red Hat Display (self-hosted variable woff2, weights 500–700, with Latin Extended subsets) for headings, KPI figures and the wordmark; Red Hat Text (self-hosted variable woff2, weights 400–700) for all interface and body copy; the platform monospace stack (Cascadia Mono / SFMono) for codes. Red Hat Display's compact, engineered curves give figures authority; Red Hat Text keeps dense tables and 12.5px labels legible at arm's length.

### Hierarchy

- **Hero** (Red Hat Display 700, 34px, 1.12 line-height, −0.024em, max 380px): the sign-in brand-plate headline "One Platform. Complete Care."; collapses to 28px at ≤860px and 25px at ≤560px.
- **Display** (Red Hat Display 700, 30px, 1.15, −0.025em, tabular numerals): KPI figures on stat plates and report cards; 26px at ≤640px. Currency is set with the rupee sign and grouped thousands (`₹11,810.00` on reports, `₹7,730` on the dashboard).
- **Title** (Red Hat Display 600, 20px, 1.25, −0.015em): topbar page title and patient profile name; topbar title shrinks to 16.5px at ≤640px.
- **Card title** (Red Hat Display 600, 15.5px, 1.3, −0.01em): every card head and the "Quick actions" strip title, with a 12.5px muted subtitle underneath.
- **Body** (Red Hat Text 400, 14px, 1.5): base text; tables use 13.5px, card copy is 13.5px, labels 12.5px, helpers 12px.
- **UI** (Red Hat Text 600, 13.5px, 1.25): buttons, nav links at weight 500, form controls at weight 400, badges at 11.5px/600.
- **Label** (Red Hat Text 600, 12.5px, 1.35): field labels and stat labels in ink-2 or muted.
- **Micro** (Red Hat Text 700, 10.5–11.5px, tracked 0.06–0.14em, uppercase): reserved for sidebar group labels, record-meta keys, print labels, status codes and eyebrow lines — never for running prose.
- **Mono** (monospace 600, 11.5–12px): invoice numbers, prescription codes, patient codes in chips, the print RX code and demo-account credentials.

### Named Rules

**The Tabular Figure Rule.** Every figure that sits in a column or compares across plates — KPI values, money, counts, table numerals — uses tabular numerals and right alignment in tables; charts and stat values never jitter when data changes.

**The Sentence-Case Rule.** Headings, card titles, buttons and labels are written in sentence case ("Book appointment", "Patient breakdown", "Collected in period"). Uppercase exists only as tracked micro-labels for wayfinding and record keys.

## Layout

**Application shell.** A fixed 256px pine sidebar sits on the left for all viewports above 1024px; the main column is offset by 256px and begins with a sticky 64px white topbar (page title and subtitle on the left, "Book appointment", the user chip and "Sign out" on the right). The page canvas is capped at 1560px, centred, padded 24px 28px 40px, and stacks its sections with an 18px gap. A white footer strip carries the copyright line, a 3px dot separator and "One Platform. Complete Care.".

**Dashboard order.** KPI row (four equal stat plates, 16px gap) → quick-actions strip (title with the vermilion tick and four equal tiles, 12px gap) → three-up charts grid (auto-fit, minmax 280px, 16px gap) → two-column split grid (Upcoming appointments, Recent invoices, 16px gap). All of it fits inside a 1440×950 first viewport.

**Shared grids.** Stats grids drop 4 → 2 columns at 1240px and to one at 640px; quick actions drop 4 → 2 at 1280px and to one at 640px; the split grid and two-column forms drop to one column at 860px; the medical-records layout is 300px sticky record nav + editor, becoming a horizontal scrolling record strip at 1024px; departments and users use a 280–340px aside + main layout that stacks at 1024px; the patient detail grid runs 4 → 2 → 1 columns at 1240px and 640px. Forms use a two-column grid with 16px row and 18px column gaps (three columns for invoice charges, single column for focused forms).

**Authentication and error layout.** At 1440×900 the sign-in page centres a 1000px two-plate card (grid 1.02fr / 0.98fr, 20px radius) on the chart-paper ground: a pine brand plate bound by a 5px vermilion rule and a white sign-in sheet. The error page centres a single 480px white sheet with the monogram, wordmark, a 28×3 vermilion tick, the status code, heading, message and one recovery button. Below 860px the auth plates stack; below 560px the capability list hides to keep the sign-in sheet above the fold.

**Responsive ladder.** 1280px (quick actions 2-up), 1240px (stats 2-up, detail grid 2-up), 1120px (record and department sidebars narrow), 1024px (sidebar becomes a 0.24s off-canvas drawer behind a 38px hamburger and a dimmed blurred overlay; topbar becomes sticky padding 12px 20px), 860px (single-column forms, split grids, auth plate; topbar subtitle and user meta collapse), 640px (tight 14px page gutters, single-column stats, flattened table padding, 232px charts, topbar subtitle hidden), 560px (auth capability list hidden), 420px (filters stack full-width).

**Print layout.** Report and list printing drops the shell (`.no-print`, sidebar, topbar, footer, toolbar) to white at full width with a two-column chart grid. The prescription sheet is an 820px paper preview on screen and an A4 page with 14mm margins on paper, carrying a 3px vermilion margin rule, 2px pine letterhead rule, uppercase section titles with vermilion ticks, the medicine table, an advice box, a follow-up chip and a signature line.

## Elevation & Depth

Depth is paper-lifting, not glass or glow. Resting cards, stat plates and quick-action tiles are white sheets with a 1px hairline border and a one-step ambient shadow; hover lifts a plate by 1px and swaps to a deeper, offset ambient shadow. The two-plate sign-in card and the prescription sheet preview are the only large floating objects, with long soft downward shadows tinted pine. Nothing uses zero-offset halos, coloured glows or backdrop blur except the mobile sidebar overlay.

**Shadow Vocabulary**
- `0 1px 2px rgba(15, 42, 34, .05)` — resting shadow on cards, stat plates, quick actions and notices; also on primary buttons tinted at 0.28 alpha.
- `0 1px 2px rgba(15, 42, 34, .05), 0 18px 40px -28px rgba(15, 42, 34, .35)` — hover lift shadow on stat plates and quick-action tiles paired with `translateY(-1px)`.
- `0 28px 64px -30px rgba(10, 36, 30, .42), 0 4px 14px rgba(10, 36, 30, .06)` — the two-plate auth card.
- `0 22px 50px -26px rgba(10, 36, 30, .4), 0 3px 8px rgba(10, 36, 30, .06)` — the prescription paper preview on the chart-paper desk.
- `14px 0 40px rgba(6, 22, 17, .42)` — the open mobile sidebar drawer; the overlay is `rgba(6, 22, 17, .55)` with a 2px blur.
- `0 2px 6px rgba(5, 18, 14, .28), inset 0 0 0 1px rgba(15, 42, 34, .08)` — the paper-tile brand mark on the pine sidebar.

**The Paper-Not-Plastic Rule.** A surface gets a shadow only because it is a sheet sitting on the chart-paper desk; inside a sheet, hierarchy comes from hairlines, tints and spacing, never from stacked shadows. Printing removes every shadow.

## Shapes

Corners are gently rounded and consistent by role: cards and stat plates use the 14px radius, buttons and inputs 9px, compact controls and small buttons 7px, badges a full 999px pill, avatars circles (the large avatar is a 16px rounded square), tiles for icons 10–12px, the brand mark 11px, the two-plate auth card 14–20px, and the prescription sheet 6px on screen and square-cut on paper. Borders are 1px hairlines in `--line` (strong edges use `#c5d2c8`); highlighted pine-tinted boxes keep a full pine border rather than a side strip. The only thick rules in the system are record-head marks (3px or 4px vermilion) and the 2px pine print letterhead rule.

**The Sheet-Edge Rule.** A box that is not a record head closes its border on all four sides. Paper sheets (cards, patient cards, print sheets) may carry clipping (`overflow: hidden`) so header rules meet the corner cleanly; form cards that hold dropdowns keep `overflow: visible`.

## Components

**Buttons** — quiet, ink-first controls. Primary buttons are pine-700 with white 13.5px/600 text, 9px 15px padding, 9px radius and a faint 1px shadow, darkening to pine-800 on hover. Outline buttons are white with a `#c8d3ca` border and ink-2 text; ghost buttons are transparent with ink-2 text and an `#e7eee8` hover fill; danger buttons are white with a `#ecc3be` border and `#a32a1f` text. Small buttons drop to 5px 10px padding, 12.5px text and 7px radius; block buttons are 11px 16px and 14px. In table rows, ghost actions turn pine-700 and hover to pine-50, while row-level destructive actions lose their border and fill `--red-bg` only on hover. All buttons share the global 2px pine-600 focus-visible outline; disabled and loading states drop to 0.65 opacity and block pointer events.

**Inputs and form controls** — hairline fields on white. Text, date, select and textarea inputs are 40px tall (textareas 92px), padded 9px 12px, with a 1px `#c8d3ca` border, 9px radius and 13.5px Red Hat Text. Hover darkens the border to `#a9bbad`; focus switches the border to pine-600 with a 3px `rgba(27, 102, 80, .16)` ring; invalid fields use a `#c9503f` border and a 3px red-tinted ring with a 12px error line beneath. Placeholders use faint on white. Selects carry an inline SVG chevron; checkboxes and radios use pine-700 as accent colour. Field labels are 12.5px/600 ink-2 with an optional muted "(optional)" suffix, spaced 6px above the control. Specialisation chips are 10px-radius checkbox tiles (auto-fill minmax 220px) that switch to a pine-600 border and pine-50 fill when checked.

**Patient-type selector (booking)** — two side-by-side radio cards at 9px radius; the selected card takes the pine-600 border, pine-50 fill and a 1px pine inner ring, with the checked radio itself carrying the state. No vermilion accent appears here.

**Cards and record heads** — the core sheet. White, 14px radius, 1px `--line` border, resting shadow. Every `.card-head` is padded 15px 20px 15px 22px with a hairline bottom divider and a 3px vermilion-600 rule positioned at the card's left edge, 16px inset from top and bottom; the title is Red Hat Display 15.5px/600 with an optional muted 12.5px subtitle, and actions or "View all" links sit on the right. The same head carries tables, forms, charts, profiles and lists.

**Stat plates** — equal KPI sheets. Padded 18px 18px 17px with a 1px border, 14px radius and resting shadow; the left column stacks a 12.5px/600 muted label, a 30px Red Hat Display tabular figure and a 12px muted sub-line; the right side holds a 42px rounded icon tile tinted pine, info, amber, green or red with a 20px Lucide-style stroke icon. Hover lifts 1px with the deep shadow. Report pages pair four appointment plates with a two-up billing row.

**Quick-action tiles** — four equal white sheets under the "Quick actions" heading (3×14 vermilion tick), padded 13px 14px, radius 14px. Each has a 38px pine-50 icon tile, a 13.5px/600 title with an 11.5px muted subtitle, and a 16px stroke arrow that turns pine and nudges 2px right on hover. The four labels are fixed: Register patient, Book appointment, Write prescription, Create invoice.

**Badges, chips and avatars** — status badges are 999px pills with 3px 9px 3px 8px padding, 11.5px/600 text and a leading 5px dot. Tones: green (positive), amber (attention), red (danger), blue/info, teal (pine) and gray (neutral). Chips are 6px-radius `#edf2ed` tags with 2px 8px padding for specialties and short metadata. Avatars are pine-tinted initials in circles (32px / 34px) or a 60px pine-700 rounded-16 tile with white Red Hat Display initials on patient profiles.

**Tables** — hairline registers. Header cells sit on a `#f6f9f5` band in 12px/600 muted text with no uppercase, padded 11px 14px and aligned left; body cells are 13.5px ink-2 with 13px 14px padding and 1px `--line-2` row rules; first and last columns carry 20px outer padding and rows end without a bottom border. Row hover is `#f8faf7`. Numeric columns are right-aligned in ink at weight 600 with tabular numerals. The table wrap scrolls horizontally on narrow screens with a slim `#c3d0c6` scrollbar; row actions sit in a right-aligned cluster.

**Alerts and messages** — full-tint inline notices at 12px radius, padded 11px 12px 11px 14px with an 18px stroke icon (circle-check, alert-circle, info) and a 26px dismiss control. Success uses `#e9f5ee` with `#0c5a3b` text, error uses a pale red tint with `#8c2117` text, info uses `#e8f2f7` with `#174a62` text. The sign-in error under the form is a 12px red line, not an alert.

**Navigation and shell** — the sidebar is pine-900 with a brand lockup (38px paper-tile monogram, 17px Red Hat Display wordmark, 10.5px tracked "OVC · STAFF WORKSPACE" line) above grouped nav: 10.5px uppercase labels in `#8faa9f` over 13.5px links in `#c9dad2` with 18px stroke icons. Links are 9px 12px, 9px radius; hover fills white at 6%, the open item fills white at 10% with white text and a 3px vermilion-500 bar hugging the left edge (8px top/bottom inset). A tagline card at the bottom holds "One Platform. Complete Care." in 14.5px display type with an 11px muted note on a 5% white tint and hairline border — no accent bar. The topbar is a white sticky strip with a 20px title and 12.5px muted subtitle; the user chip is a pill with a 34px pine-100 avatar and two-line name/role; "Sign out" is a quiet ghost link.

**Authentication plates** — the deepest expression of the world. The pine brand plate runs a 158° gradient from pine-800 through pine-900 to `#0a241e`, bound on the left by a 5px vermilion-500 rule and holding a quiet open-ring echo in the corner. It carries the brand lockup, the 34px hero headline, a 14.5px supporting paragraph, a four-item capability strip (Patients, Appointments, Prescriptions, Billing) with 12×2 vermilion ticks above a hairline, and the "OVC · Staff workspace" footer line. The white sign-in sheet opens with a 28×3 vermilion-600 tick above the 22px heading, then 40px fields, a full-width 44px pine primary button, a dashed demo-account slip listing the three demo logins in mono chips, and the create-account link. The error sheet uses the same tick-over-heading grammar.

**Prescription sheet** — the printable artifact. On screen it is an 820px white sheet with a 4px vermilion binding edge on the left, a 2px pine letterhead rule, pine monogram tile, "OneVistaCare" wordmark with "OVC · Staff workspace", an uppercase vermilion "Prescription" label, mono RX code, patient/doctor meta grid, pine uppercase section titles each preceded by a 3×11 vermilion tick, a hairline medicines table with a `#f6f9f5` header band, an advice box on surface-2, a pine-50 follow-up chip, and a signature line. On paper it prints at A4 with 14mm margins, keeps the vermilion left rule at 3px, preserves tints with `print-color-adjust: exact`, and drops the toolbar.

**Charts** — pure canvas, no library. Bars have 4px rounded tops, an 8–38px width and a vertical gradient of the series colour; lines are 2.2px strokes with round caps, white 4px points and a soft area fade; doughnuts have a 62% inner cut-out, white 2px segment gaps, a centre total and a legend (right on wide boxes, wrapped underneath on narrow). Axis ticks and labels are 11px Red Hat Text in muted; grid lines are `#e3eae4` with a `#c5d2c8` baseline. Whole-count axes always use integer tick steps (0, 3, 6, 9, 12), currency axes prefix the rupee sign with compact k ticks; rotated bar labels turn 36° and sit wholly below the baseline with side room reserved so full names never clip. Empty charts print "No data available for this chart yet." on canvas.

**Tables and filters toolbar** — toolbars sit above cards as a flex row: search and filter fields (38px tall inside a toolbar, search grows from 260px), primary filter button, ghost reset, and the page-level actions on the right. Compact filters hold inline 12.5px labels beside their controls.

**Empty states** — centred inside the card body, 13.5px muted message with an optional quiet outline button; no illustration.

## Do's and Don'ts

### Do:
- **Do** put the vermilion margin rule only where a record begins: `.card-head::before` (3px left rule), the active nav item and open medical record (3px left rule), the quick-actions title tick (3×14), the auth/error heading tick (28×3), the sign-in brand plate (5px binding edge) and the prescription sheet (4px on screen, 3px in print).
- **Do** use pine-700 (#14513f) for primary buttons, links and row actions, pine-800 for primary hover and pine-600 for focus rings, selected borders and accent colours.
- **Do** ground every signed-in page on chart paper (#f1f4ef) with white sheets (#ffffff), a 1px `#dce4dd` hairline border and the 14px card radius.
- **Do** set headings and figures in Red Hat Display (30px/700 tabular figures, −0.025em) and every control, label and cell in Red Hat Text, self-hosted from `css/fonts/`.
- **Do** keep status as a dot-led pill on its tinted background (green completed/paid, amber pending, red cancelled/unpaid, blue scheduled, gray inactive) and reuse the same hue for the same state everywhere.
- **Do** give whole-count charts integer axis steps, put `₹` and grouped thousands on money, and keep chart labels untruncated at 1440px.
- **Do** keep focus visible with the 2px pine-600 outline (offset 2px) and honour `prefers-reduced-motion: reduce` by collapsing transitions and animations to 0.01ms.
- **Do** brand every sheet and printable page with OneVistaCare / OVC and the tagline "One Platform. Complete Care.".

### Don't:
- **Don't** use vermilion as a button fill, link colour, selected-card state, alert bar, total-box border, tagline-card border or full-width top stripe; those are not record heads.
- **Don't** print blue SaaS gradients, glassmorphism, neon halos or zero-offset coloured shadows; shadows only lift white paper from the desk.
- **Don't** use emoji or text glyphs (`×`, arrows) as icons; controls use inline Lucide-style stroke SVGs with `aria-hidden="true"` and an accessible name, and icon-only buttons carry `aria-label`.
- **Don't** use #64766f (faint) for body copy on chart paper; it is reserved for placeholders and micro-labels on white or surface-2.
- **Don't** rely on cream or warm paper grounds, serif display faces, system display fonts or external CDNs; all fonts ship from the app.
- **Don't** let uppercase spread beyond tracked micro-labels (sidebar groups, record keys, print labels, status codes) and never use it for headings, buttons or table headers.
- **Don't** put technology-stack, framework, database, cache or "project" wording anywhere in the interface, page titles, print sheets or footers.
- **Don't** use forced single-letter abbreviations or invented copy in place of the real labels — the four quick actions read Register patient, Book appointment, Write prescription, Create invoice.
