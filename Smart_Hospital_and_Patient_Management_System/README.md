# OneVistaCare

**One Platform. Complete Care.**

![Java 21](https://img.shields.io/badge/Java-21-ED8B00)
![Jakarta EE 10](https://img.shields.io/badge/Jakarta%20EE-10-14513f)
![Hibernate 6.2](https://img.shields.io/badge/Hibernate-6.2.6-59666C)
![MySQL 8](https://img.shields.io/badge/MySQL-8-4479A1)
![Tomcat 10.1](https://img.shields.io/badge/Tomcat-10.1-F8DC75)
![Maven](https://img.shields.io/badge/Maven-3.9-C71A36)

OneVistaCare (OVC) is a hospital and patient management workspace that follows a visit from first registration to final payment in one connected application. Front-desk staff, doctors and administrators use the same role-aware workspace to register patients, keep medical records, book conflict-free appointments, write prescriptions, raise and settle invoices, and review daily activity.

The interface is built around an **OPD case sheet and prescription pad**: chart-paper ground, white hairline sheets, pine ink and a single vermilion margin rule that marks where every record begins. No CSS framework, no runtime CDN dependencies, and charts drawn on plain HTML canvas.

![OneVistaCare dashboard](docs/screenshots/dashboard.png)

## Features

- **Patients & medical records** — Register and edit patients with demographics, contact details, blood group and emergency contact; search and filter the directory; keep a per-patient medical record covering allergies, chronic conditions, medical history, family history and notes.
- **Appointments with first-time booking** — Book for an existing patient, or for someone visiting for the first time: the booking form registers the patient and creates the appointment in a single step. Bookings are checked against the doctor's consulting days, consulting hours and existing slots, so conflicts are rejected with a clear message. Update statuses (Scheduled, Completed, Cancelled) and filter by date, doctor or status.
- **Prescriptions & printable sheet** — Write multi-medicine prescriptions with dosage, frequency, duration and instructions, plus diagnosis, advice and follow-up date. Every prescription renders as a printable A4 sheet with letterhead, medication table, advice box and signature line.
- **Billing & payments** — Raise invoices with consultation fee, medicine charges, other charges and discount; totals are calculated automatically. Record full or partial payments with method and transaction reference; invoice status moves between Unpaid, Partially paid, Paid and Cancelled as payments are posted, and outstanding balances stay visible.
- **Doctors & departments** — Doctor profiles with auto-generated codes, qualifications, specialisation chips, consulting days/hours, consultation fee and department assignment. Departments track code, location, phone and their doctors.
- **Dashboard & reports** — KPI plates, four one-click quick actions (Register patient, Book appointment, Write prescription, Create invoice), an appointment-status chart, monthly appointment volume, revenue trend, upcoming appointments and recent invoices. Reports add a date-range filter with status, doctor and department breakdowns and billed-versus-collected totals, all print-friendly.
- **Accounts & access control** — Session login with a servlet filter that guards every page and JSP view, keeps `/users` administrator-only, validates registration and redirects already-signed-in users away from the auth pages. New self-registered accounts start with receptionist access.

## Screenshots

| Sign in | Patients |
| --- | --- |
| ![Sign in](docs/screenshots/login.png) | ![Patients](docs/screenshots/patients.png) |

| Book an appointment (first-time patient) | Printable prescription |
| --- | --- |
| ![Book an appointment](docs/screenshots/appointment-booking.png) | ![Printable prescription](docs/screenshots/prescription-print.png) |

| Create an invoice | Reports |
| --- | --- |
| ![Create an invoice](docs/screenshots/invoice-form.png) | ![Reports](docs/screenshots/reports.png) |

## Tech stack

| Layer | Technology |
| --- | --- |
| Language | Java 21 |
| Web | Jakarta Servlet 6.0, JSP 3.1, JSTL 3.0 |
| Persistence | Hibernate ORM 6.2.6 (Jakarta Persistence 3.1), MySQL 8 via `mysql-connector-j` 8.0.33 |
| Server | Apache Tomcat 10.1 (Jakarta EE 10) |
| Build | Apache Maven, WAR packaging (`SmartHospital.war`) |
| Frontend | Hand-written CSS, vanilla JavaScript, HTML5 canvas charts, self-hosted Red Hat Display & Red Hat Text |

The architecture is a layered servlet application: `servlet → service → dao → Hibernate entity`. Servlets are annotation-mapped (`/patients`, `/appointments`, …), JSP views live under `WEB-INF`-style forwards in `/views` and can only be reached through the `AuthenticationFilter`.

## Getting started

### Prerequisites

- JDK 21
- Maven 3.9+
- MySQL 8 running on `localhost:3306`
- Apache Tomcat 10.1 (Tomcat 9 or older will not work: the app uses the `jakarta.*` namespace)

### 1. Clone the repository

```bash
git clone https://github.com/BloodIGRIS/OneVistaCare.git
cd OneVistaCare
```

### 2. Configure the database

The real `hibernate.cfg.xml` is git-ignored so local credentials stay out of the repository. Copy the template and fill in your MySQL username and password:

```bash
# macOS / Linux
cp src/main/resources/hibernate.cfg.xml.example src/main/resources/hibernate.cfg.xml

# Windows PowerShell
Copy-Item src/main/resources/hibernate.cfg.xml.example src/main/resources/hibernate.cfg.xml
```

Open `src/main/resources/hibernate.cfg.xml` and set:

```xml
<property name="hibernate.connection.username">root</property>
<property name="hibernate.connection.password">YOUR_MYSQL_PASSWORD</property>
```

That is the only database setup required:

- The JDBC URL contains `createDatabaseIfNotExist=true`, so the `smarthospital` database is created on first run.
- Hibernate runs with `hbm2ddl.auto=update`, creating or updating the tables.
- On startup, `DataInitializer` seeds demo data (departments, specialisations, doctors, patients, appointments, prescriptions, invoices, payments and the three demo accounts) **only if the `users` table is empty**.

Prefer a manual schema? `database/schema.sql` creates the same database and tables (schema only — demo data still comes from the seeder).

### 3. Build

```bash
mvn clean package
```

This produces `target/SmartHospital.war`.

### 4. Deploy to Tomcat 10.1

Copy the WAR into Tomcat's `webapps` directory and start the server:

```bash
cp target/SmartHospital.war "$CATALINA_HOME/webapps/"
"$CATALINA_HOME/bin/startup.sh"     # startup.bat on Windows
```

Or, from Eclipse: **File → Import → Existing Maven Projects**, select this folder, add the project to a Tomcat 10.1 server and start it.

The context path comes from `<finalName>SmartHospital</finalName>` in `pom.xml`, so the app is served at:

**http://localhost:8080/SmartHospital/login**

The first request may take a few seconds while Hibernate creates the tables and seeds demo data.

## Demo accounts

| Role | Username | Password | Access |
| --- | --- | --- | --- |
| Administrator | `admin` | `admin123` | Full workspace access plus the Users module |
| Doctor | `doctor` | `doctor123` | Same operational workspace: patients, appointments, prescriptions, billing, reports |
| Receptionist | `reception` | `reception123` | Front-desk flow: registration, appointments, billing |

The sign-in page lists these accounts for convenience. New accounts created from **Create account** (`/register`) start with receptionist access.

The seeded workspace contains five departments (Cardiology, Neurology, Orthopedics, Pediatrics, Dermatology), six doctors, six patients, sixteen appointments, plus prescriptions, invoices and payments so every chart and list has data on first open.

## Application routes

| Path | Module |
| --- | --- |
| `/login`, `/register`, `/logout` | Session and account creation |
| `/dashboard` | KPI plates, quick actions, charts, upcoming appointments and recent invoices |
| `/patients` | Patient directory, registration and editing |
| `/medical-records` | Patient medical history editor |
| `/doctors`, `/departments` | Doctor and department directory |
| `/appointments` | Booking calendar, first-time patient booking and status updates |
| `/prescriptions` | Prescription writer and printable sheet |
| `/invoices`, `/payments` | Billing and payment collection |
| `/reports` | Date-range activity and billing reports |
| `/users` | Staff accounts (administrators only) |

## Project structure

```text
.
├── database/
│   └── schema.sql                     MySQL schema (tables only)
├── docs/screenshots/                  README captures
├── src/main/java/com/smarthospital/
│   ├── dao/, daoimpl/                 DAO contracts and Hibernate implementations
│   ├── dto/                           Dashboard and report aggregates
│   ├── entity/                        11 JPA entities (Patient, Doctor, Appointment, Invoice, …)
│   ├── filter/                        AuthenticationFilter
│   ├── service/                       Business rules and validation
│   ├── servlet/                       14 annotation-mapped servlets
│   └── utility/                       HibernateUtil, DataInitializer, WebUtil
├── src/main/resources/
│   └── hibernate.cfg.xml.example      Local database config template
├── src/main/webapp/
│   ├── css/                           Design tokens, components, pages, print styles, fonts/
│   ├── js/                            Validation, shell behaviour, canvas charts
│   ├── images/favicon.svg
│   ├── views/                         JSP pages + common header, sidebar, footer, messages
│   ├── login.jsp, register.jsp, error.jsp
│   └── WEB-INF/web.xml
├── DESIGN.md                          Visual design system ("Case Sheet")
├── PRODUCT.md                         Product truth and scope
└── pom.xml
```

## Design system

The visual identity is documented in [`DESIGN.md`](DESIGN.md), with a machine-readable sidecar in [`.impeccable/design.json`](.impeccable/design.json).

- **Direction — "Case Sheet"** — a chart-paper ground (`#f1f4ef`), white hairline sheets, pine ink for structure and actions (`#0e3128` sidebar, `#14513f` primary) and a single **vermilion margin rule** (`#c63d2b`) reserved for record heads: card headers, the active navigation item, the open medical record, the sign-in/error heading tick and the prescription sheet edge.
- **Type** — self-hosted Red Hat Display for headings and tabular figures, Red Hat Text for interface copy, and monospace for codes quoted at the desk (invoice numbers, prescription codes, demo credentials).
- **Components** — equal KPI plates, four labelled quick-action tiles, hairline tables, dot-led stamped status pills, two-plate sign-in card and an A4 prescription sheet with print styles.
- **Accessibility** — visible pine focus rings, AA-contrast text tokens, reduced-motion handling and layouts down to 360px (off-canvas sidebar drawer below 1024px).
- Currency is formatted in Indian rupees (`₹`) with the `en_IN` locale.

## Security note

OneVistaCare is a demo and academic management system, not a production clinical system. Demo account passwords are stored in plain text, and the app is designed to be served over local HTTP. Before any real-world deployment, add password hashing, CSRF protection, rate limiting and HTTPS.

## Credits

- **Red Hat Display** and **Red Hat Text** by Red Hat, self-hosted under the SIL Open Font License 1.1 (`src/main/webapp/css/fonts/`).
- Icons are hand-authored inline stroke SVG; charts are drawn with the Canvas API and require no third-party library.
