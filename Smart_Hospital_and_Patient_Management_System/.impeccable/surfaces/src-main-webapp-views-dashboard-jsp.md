---
version: 1
slug: "src-main-webapp-views-dashboard-jsp"
primary_target: "src/main/webapp/views/dashboard.jsp"
related_targets: ["src/main/webapp/login.jsp","src/main/webapp/views/reports.jsp","src/main/webapp/views/printPrescription.jsp"]
---

# Surface brief — OneVistaCare staff workspace

**Scope:** Whole staff web app — sign-in, create account, error, shell, dashboard, patients & medical records, doctors, departments, appointments (registered + first-time), prescriptions + printable sheet, invoices, payments, reports, user accounts.
**Mode:** Operate
**Audience:** Hospital front-desk receptionists, doctors (same operational access), billing staff and the administrator, at a counter or desk all shift with patients, phones and colleagues competing for attention.
**Job:** Find the next patient task and finish it in seconds — register, book, prescribe and print, bill, collect, review — with clear states and no lost detail.
**Constraints:** Frontend only (JSP/CSS/JS + self-hosted fonts). No Java, routes, EL names, form fields, session or role logic changes. No external CDNs. WCAG AA contrast; 360px–desktop responsive; reduced-motion safe. No project/technology-stack copy anywhere.
**Proof:** Demo dataset (12 patients' worth of seeded records, 16 appointments, 11 invoices, 9 payments, 6 prescriptions) shown live; the task flows themselves are the proof.

## Direction decision

**Chosen direction:** *Case Sheet* — grounded candidate 7 of 7 (OPD case sheet & prescription pad).
**Grounded list, ordered by resonance:** 1 OPD token/queue display; 2 nursing-station ward board; 3 bedside vitals monitor; 4 hospital wayfinding signage; 5 pharmacy dispensing label; 6 hospital bill/receipt book; 7 OPD case sheet & prescription pad.
**Challenger verdicts (fused, weighed on audience identification × product clarity):**
- ikeda-datamatics — declined (art-data wall; no status colour). Raised: measured numerics — tabular figures, aligned money columns, crisp chart ticks.
- vernacular-ephemera-cassette-j-card — declined (handwriting and hard side-A/B halves hurt scanning). Raised: chart identity through the vermilion margin rule and sheet codes.
- crouwel-grid-specimen — declined (poster letterforms are not working UI). Raised: typographic discipline — 4/8px rhythm, Red Hat Display/Text scale, no reflexive uppercase micro-labels.
- japanese-high-density-web — declined (too dense for a calm clinical tone). Raised: practical density — hairline tables, compact toolbars, 13–14px working text.
- pop-culture-shelf-doujin-event-catalog — declined (newsprint stamp grid is a costume here). Raised: indexed records — record codes as stamped mono chips wherever staff quote one.
- editorial-sequence-montage-botanical-folio-season — declined (cream plates, botanical tone). Raised: fixed-scale comparability — equal KPI plates, consistent card measure, shared chart baselines.
No challenger beats Case Sheet on both axes.

## Direction contract

**THESIS:** The staff app is a well-kept clinical record: every screen behaves like a clean case sheet, legible at a glance and quick to write on. It refuses the generic blue SaaS dashboard and the old project-demo look.

**OWN-WORLD:** Cool chart-paper ground (#F1F4EF), white sheets, deep pine ink (#14513F with #0E3128 sidebar) and one vermilion margin rule (#C63D2B) marking the start of every record — active nav item, card header, auth panel, print sheet. Red Hat Display for headings and figures, Red Hat Text for UI; hairline tables, stamped status pills with a leading dot, mono code chips, authored OVC monogram (open ring + check).

**STORY:** A staff member signs in, reads today's figures, picks one of four quick actions (register patient, book appointment, write prescription, create invoice), and trusts every state — success, empty, pending, overdue — to be colour-coded and readable. The same patient, appointment and money facts follow them from list to form to printable prescription.

**FIRST VIEWPORT:** Sign-in at 1440×900: two-plate card on chart paper — deep pine brand panel with vermilion binding rule, OVC monogram, headline "One Platform. Complete Care.", capability list and "OVC · Staff workspace"; beside it the white sign-in sheet, demo-account slip and create-account link. Dashboard at 1440×900: 256px pine sidebar (monogram, grouped nav, tagline card), 64px white topbar (title, Book appointment, user chip, Sign out), then a four-plate KPI row, four-tile quick-action strip, three trend charts and the upcoming-appointments / recent-invoices tables on the chart-paper canvas.

**FORM:** Chosen form: OPD case sheet & prescription pad. Ordered-list position: 7 of 7 grounded candidates. seed:9873cced1bb99250

**FINISH:** "unreviewed and undocumented is unfinished; this build ends with the finish review, the verdict, DESIGN.md, and every shipping raster carrying its provenance"
