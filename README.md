# CardioGuard AI

A college MVP for a connected heart-care workflow. The two supplied requirement PDFs are at the project root. The idea document adds multilingual support, government-scheme guidance, voice help and report reading; those need external data/services and are outside this six-hour MVP. The prototype keeps its risk panel explicitly labelled as simulated demonstration content and does not generate medical diagnoses.

## Stack

- React, Vite, Recharts and Lucide
- Java 21, Spring Boot 3, Spring Security, JWT and JPA
- MySQL 8+

## Run locally

1. Install Java 21 and Maven, Node.js 20+, and MySQL 8. Start the MySQL Windows service (often named `MySQL80`) from Services or with an elevated PowerShell session:

   ```powershell
   Start-Service MySQL80
   ```

2. Create a database and a local application user (or set the `DB_*` environment variables to an existing account):

   ```sql
   CREATE DATABASE cardioguard CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
   CREATE USER 'cardioguard_app'@'localhost' IDENTIFIED BY 'choose-a-local-password';
   GRANT ALL PRIVILEGES ON cardioguard.* TO 'cardioguard_app'@'localhost';
   FLUSH PRIVILEGES;
   ```

3. Start the API from `backend`:

   ```powershell
   cd backend
   $env:DB_URL = 'jdbc:mysql://localhost:3306/cardioguard?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC'
   $env:DB_USERNAME = 'cardioguard_app'
   $env:DB_PASSWORD = 'your-local-mysql-password'
   mvn spring-boot:run
   ```

   Spring Boot loads the ignored `backend/.env` file for the JWT signing key and local demo seeding. Keep that file private. Tables are created with Hibernate `ddl-auto=update`.

4. In another terminal, from the project root:

   ```powershell
   npm install
   npm run dev
   ```

   The UI uses `http://localhost:8080/api`. Set `VITE_API_URL` in a root `.env` file if the API uses another address. Set `CORS_ORIGIN` in the backend environment when the frontend uses another origin.

## Demo accounts

With the local `demo.seed-enabled=true` setting, the API seeds these accounts on first launch:

| Role | Email |
| --- | --- |
| Patient | `patient@cardioguard.demo` |
| Cardiologist | `doctor@cardioguard.demo` |
| Admin | `admin@cardioguard.demo` |

Find the randomly generated local passwords in the ignored file `backend/demo-credentials.local.md`. Public registration accepts Patient, Cardiologist, and Admin roles for this college demonstration. Unrestricted Admin self-registration is not suitable for production; production deployment must use verified or approved Admin accounts. Passwords and the JWT signing key are kept in ignored local files; no default signing key or demo password is committed.

## Included workflows

- JWT login, registration for Patient, Cardiologist and Admin with name/email/phone/password, BCrypt password hashing and role-protected API routes.
- Patient: dashboard, demo risk panel, appointments, report upload/download, medication reminder toggles, health profile summary and sample care plan.
- Cardiologist: assigned-patient list, appointment list, report review sample and saved patient observation/care-plan notes.
- Admin: user list, maintenance ticket creation, assignee, priority and status changes.
- MySQL-backed users, appointments, reports, care notes and maintenance tickets.

Several charts, measurements, reminders, profile details and report-review examples are sample data for presentation. The report upload flow stores real uploaded PDF/PNG/JPEG bytes in MySQL. Care notes are for demo care coordination. No clinical prediction or advice is produced.

## API overview

- `POST /api/auth/register` (PATIENT, CARDIOLOGIST or ADMIN for the college demo), `POST /api/auth/login`, `GET /api/me`, `PUT /api/me/profile`
- `GET|POST /api/appointments`; `PATCH /api/doctor/appointments/{id}`
- `GET /api/doctor/patients`, `GET /api/doctor/reports`, `GET /api/doctor/reports/{id}/download`, `POST /api/doctor/care-notes`
- `GET|POST /api/reports`, `GET /api/reports/{id}/download`, `GET /api/care-notes`
- `GET /api/admin/users`, `GET|POST /api/admin/tickets`, `PATCH /api/admin/tickets/{id}`

Protected requests use `Authorization: Bearer <token>`. API validation failures return standard Spring HTTP errors. Uploads are capped at 10 MB and limited to PDF, PNG or JPEG.

## Environment verification

Build the production frontend with `npm ci` followed by `npm run build`. From `backend`, run `mvn clean verify`. The backend integration tests use an isolated H2 in-memory database to verify registration, phone validation, BCrypt storage, JWT login for all three roles, and role authorization. They do not connect to MySQL; verify the actual MySQL connection separately with the local MySQL service running.
