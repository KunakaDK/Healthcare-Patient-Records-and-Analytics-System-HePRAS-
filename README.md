# HePRAS: Healthcare Patient Records and Analytics System

[![Build](https://github.com/KunakaDK/Healthcare-Patient-Records-and-Analytics-System-HePRAS-/actions/workflows/ci.yml/badge.svg)](https://github.com/KunakaDK/Healthcare-Patient-Records-and-Analytics-System-HePRAS-/actions/workflows/ci.yml)

A desktop system for a clinic: patients, doctors' schedules, appointments, consultations, treatments and billing, with role-based access control, ACID transactions and basic analytics. Oracle Database holds the data and much of the business logic (procedures, functions, triggers, views); a layered Java backend accesses it through a HikariCP pool; a JavaFX frontend provides the interface.

Team project (3 people), *Database Administration*, GCSE2, ENSA Tétouan, 2025–2026. The full report (French) is in [`docs/report_hepras.docx`](docs/report_hepras.docx).

## Architecture

```
JavaFX frontend (healthcare-frontend)
  FXML views + controllers + dialogs
        │
        ▼
Java backend library (healthcare-backend)
  facade → service → DAO (interfaces + JDBC implementations)
  validation, DTOs, transactions, exceptions, PDF export with iText
        │  HikariCP connection pool
        ▼
Oracle Database (Database/)
  tables, PL/SQL procedures and functions, triggers, views, roles and privileges
```

| Layer | Contents |
|---|---|
| `Database/` | SQL scripts, run in order `00` → `07`: setup, tables, procedures, functions, triggers, views, security (roles/RBAC), sample data |
| `healthcare-backend/` | models and enums, DAO interfaces and JDBC implementations, services, facades, validation, transaction handling, PDF export (iText); `.jrxml` report layouts are included as templates |
| `healthcare-frontend/` | JavaFX application (`ma.ensa.healthcare.ui.MainApp`): login, dashboard, patients, doctors, appointments, consultations, invoices, settings |

## Running

Requirements: **JDK 23** (the backend targets Java 23), Maven, and an Oracle Database (e.g. Oracle XE 21c, service `XEPDB1`).

1. **Database:** run the scripts in `Database/` in numeric order. `00_fix_setup.sql` creates the application user.
2. **Configuration:** connection settings are in `healthcare-backend/src/main/resources/application-<env>.properties` (`APP_ENV` selects `dev` or `test`, default `dev`). Any property can be overridden by an environment variable named after it, for example:

   ```bash
   export DB_URL=jdbc:oracle:thin:@localhost:1521/XEPDB1
   export DB_USERNAME=healthcare_admin
   export DB_PASSWORD=<your password>
   ```

   The committed values are local development defaults matching `00_fix_setup.sql`; change both for any shared deployment.
3. **Build and launch**

   ```bash
   (cd healthcare-backend && mvn install -DskipTests)
   (cd healthcare-frontend && mvn javafx:run)
   ```

GitHub Actions builds both modules on every push.
