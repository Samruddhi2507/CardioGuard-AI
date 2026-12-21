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
   $env:DB_URL = 'jdbc:mysql://localhost:3306/cardioguard?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC'
   $env:DB_USERNAME = 'cardioguard_app'
   $env:DB_PASSWORD = 'your-local-mysql-password'
   $env:JWT_SECRET = 'replace-this-with-a-random-secret-of-at-least-32-characters'
   mvn spring-boot:run
   ```

   Tables are created with Hibernate `ddl-auto=update`. Do not use the development JWT secret outside a local demo.

4. In another terminal, from the project root:

   ```powershell
   npm install
   npm run dev
   ```

   The UI uses `http://localhost:8080/api`. Set `VITE_API_URL` in a root `.env` file if the API uses another address. Set `CORS_ORIGIN` in the backend environment when the frontend uses another origin.

## Demo accounts

The API seeds these accounts on first launch (password for each: `demo1234`):

| Role | Email |
| --- | --- |
| Patient | `patient@cardioguard.demo` |
| Cardiologist | `doctor@cardioguard.demo` |
| Admin | `admin@cardioguard.demo` |

Public registration is patient-only. Cardiologist and admin accounts are provisioned by the seed data; the UI also has no-account demo access which uses browser sample data without a JWT.

## Included workflows

- JWT login, patient registration, BCrypt passwords and role-protected API routes.
- Patient: dashboard, demo risk panel, appointments, report upload/download, medication reminder toggles, health profile summary and sample care plan.
- Cardiologist: assigned-patient list, appointment list, report review sample and saved patient observation/care-plan notes.
- Admin: user list, maintenance ticket creation, assignee, priority and status changes.
- MySQL-backed users, appointments, reports, care notes and maintenance tickets.

Several charts, measurements, reminders, profile details and report-review examples are sample data for presentation. The report upload flow stores real uploaded PDF/PNG/JPEG bytes in MySQL. Care notes are for demo care coordination. No clinical prediction or advice is produced.

## API overview

- `POST /api/auth/register`, `POST /api/auth/login`, `GET /api/me`, `PUT /api/me/profile`
- `GET|POST /api/appointments`; `PATCH /api/doctor/appointments/{id}`
- `GET /api/doctor/patients`, `GET /api/doctor/reports`, `GET /api/doctor/reports/{id}/download`, `POST /api/doctor/care-notes`
- `GET|POST /api/reports`, `GET /api/reports/{id}/download`, `GET /api/care-notes`
- `GET /api/admin/users`, `GET|POST /api/admin/tickets`, `PATCH /api/admin/tickets/{id}`

Protected requests use `Authorization: Bearer <token>`. API validation failures return standard Spring HTTP errors. Uploads are capped at 10 MB and limited to PDF, PNG or JPEG.

## Environment verification

Build the production frontend with `npm ci` followed by `npm run build`. Build the backend from `backend` with `mvn clean package`. The backend build needs Java 21 and Maven; live API/database verification also needs a running MySQL 8 server and the environment variables above.
