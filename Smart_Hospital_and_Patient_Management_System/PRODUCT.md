# Product

<!-- impeccable:product-schema 1 -->

## Platform

web

## Users

Hospital staff working a shift at a desk, clinic counter or on a tablet: front-desk receptionists and doctors (who share the same operational access), billing staff, and the administrator who manages staff accounts and departments. They use the system many times a day while patients, phones and colleagues compete for attention.

## Product Purpose

OneVistaCare is the staff workspace for running a hospital's daily patient flow: registering patients with medical records, maintaining the doctor and department directory, booking conflict-free appointments (including registering first-time patients in the same step), writing prescriptions, raising invoices, recording payments and reviewing activity reports. Success means any staff member can finish the next patient-facing task in seconds, with no lost visits, wrong slots, missed balances or paperwork re-entry.

## Positioning

One connected path from first registration to final payment, in a single role-aware workspace — first-time patients can be registered and booked in one form, and their prescriptions print as a clean patient copy.

## Operating Context

Browser-based staff portal served from a Java web application (Tomcat, JSP, Hibernate, MySQL) at `/SmartHospital`. Desktop-first with tablet and phone use in corridors and at counters. Currency is Indian rupees (₹, en-IN formatting). Seeded demo data and demo staff accounts are shown on the sign-in page for evaluation. Prescriptions are handed to patients as printed A4 sheets.

## Capabilities and Constraints

- Confirmed modules: dashboard, patients and medical records, doctors, departments, appointments (registered and first-time booking), prescriptions with printable patient copy, invoices, payments, reports, user accounts.
- Roles: `ADMIN`, `DOCTOR`, `RECEPTIONIST`; doctors share receptionist-level access; user administration is admin-only.
- Passwords are intentionally stored in plain text (explicit user decision) — not part of UI scope.
- Technical constraints: UI work must not change Java backend code, Hibernate entities, servlets, filters, routes, JSP EL expressions, form field names, session handling, database structure or role permissions.
- Frontend runs without external CDNs; all fonts and assets are self-hosted in the webapp.

## Brand Commitments

- Name: **OneVistaCare**
- Short name: **OVC**
- Tagline: **One Platform. Complete Care.**
- The interface must read as a finished hospital product, not a student or engineering project: remove all technology-stack, framework, cache-demo and relational-database commentary from user-facing screens.
- Colour, sidebar treatment and typography are chosen by the designer on brand, healthcare, usability and accessibility grounds — no forced blue/navy theme.

## Evidence on Hand

- Demo dataset seeded by `DataInitializer`: 3 staff accounts (admin, doctor, reception), 5 departments, 8 specializations, 6 doctors, 6 patients with linked medical records, 16 appointments, 6 prescriptions (13 medicine lines), 11 invoices, 9 payments.
- Sign-in page lists the three demo accounts (admin, doctor, reception) for evaluation.
- No photography, custom illustration library, logo files or marketing copy exist in the repository; any brand mark is authored for this work.

## Product Principles

1. One connected path: registration, booking, prescription and payment meet in the same patient record.
2. Staff speed first: scannable tables, obvious next action, low-friction forms.
3. Calm trust: accessible contrast, consistent spacing, clear states, no decoration for its own sake.
4. Product voice, never project voice: speak about care and operations, not about the technology.
5. Role-aware without friction: the same shell serves every staff role; only permission and data change.

## Accessibility & Inclusion

- Text and essential UI meet WCAG AA contrast (4.5:1 body/informational text, 3:1 large text and UI boundaries); placeholders and muted metadata remain readable.
- Keyboard-visible focus states on every control; labelled inputs and buttons; icon-only controls carry accessible names.
- Layouts remain usable from 360px phones through wide desktops with no horizontal page scroll.
