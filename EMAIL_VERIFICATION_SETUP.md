# AcademiaConnect — Email verification setup

This update is based on your team's uploaded Academia repository snapshot. It keeps the React/Vite frontend, Java Spring Boot backend and PostgreSQL schema. It completes the partially implemented email OTP flow and replaces the old frontend-only login.

## Before running

**Security action for the team:** The original configuration included mail credentials and a database password. Revoke the old Google App Password immediately, create a new one, and rotate the database password if it was shared/committed. Removing a secret from a new commit does not erase it from Git history. Ask the repository owner to review the history and restrict access. Do not put the replacement values into Git, screenshots, a ZIP, or chat.

- JDK 17+ (your MacBook's JDK 21 is suitable); use a **full JDK**, not just a runtime.
- Node.js version supported by your installed Vite (use Node 22.12+ or a current LTS).
- A running PostgreSQL instance (this project does **not** use MySQL).
- A team Gmail account with 2-Step Verification enabled and a newly generated Google App Password. Manage App Passwords at https://myaccount.google.com/apppasswords. Some managed accounts do not allow App Passwords; use an account your team is authorized to use.

## 1. PostgreSQL

The default URL is `jdbc:postgresql://localhost:5432/AcademiaPortal`. Use your team's existing database and credentials if it is already running. Otherwise create a local database with the exact name (preserve uppercase letters):

```sql
CREATE DATABASE "AcademiaPortal";
```

Run this as your local PostgreSQL admin in pgAdmin or psql. Do not recreate or delete your team's existing database.

The existing `users` table already contains emailVerified, verificationOtpHash and otpExpiry. Hibernate's development `ddl-auto=update` adds the four nullable fields for OTP attempts, resend timing and hourly email count; back up an existing database before running schema changes. No manual ALTER is required for a typical local installation.

## 2. Start Spring Boot (MacBook Terminal 1)

Extract the ZIP, open the extracted Academia-main folder in Terminal, and run:

```bash
cd "AcademiaPortal(backend)"
export DB_URL='jdbc:postgresql://localhost:5432/AcademiaPortal'
export DB_USERNAME='postgres'
printf 'Local database password: '; read -s DB_PASSWORD; printf '\n'
export DB_PASSWORD
export MAIL_USERNAME='your-team-account@gmail.com'
printf 'New Gmail App Password (without spaces): '; read -s MAIL_PASSWORD; printf '\n'
export MAIL_PASSWORD
bash mvnw spring-boot:run
```

Type your own passwords when prompted (nothing is displayed). Replace the example email with your team sender. If IntelliJ is your IDE, configure the same environment variables in the Spring Boot Run Configuration instead. The application should start on port **8081**. Environment variables are terminal-session-specific.

If the included Maven wrapper fails to download Maven, install Maven locally and use `mvn spring-boot:run` with the same variables. If you have a different PostgreSQL database name, username or port, update DB_URL and DB_USERNAME.

## 3. Start React (MacBook Terminal 2)

From the extracted project root (the folder containing package.json):

```bash
npm ci
npm run dev
```

Open **http://localhost:5173** (or the exact URL Vite prints). Vite's proxy forwards /api requests to Spring Boot at localhost:8081. Open the React website, not localhost:8081, for the UI.

## 4. Demonstrate it at your final review

1. Click **Create an account**.
2. Choose Student or Recruiter, enter a real email that you can access, and a password at least 8 characters long.
3. Open the received AcademiaConnect email. Check Spam if needed.
4. Enter a wrong six-digit code first: the portal rejects it and shows remaining attempts.
5. Enter the actual six-digit code: the account becomes ACTIVE and the verification code is cleared.
6. Sign in using the registered email and password. The dashboard uses the authenticated, database-assigned role.
7. Refresh the page to demonstrate the real backend session. Logout, then try signing in again.
8. To test pending login, create a second account, return to Sign in without verifying, enter the same credentials, and show that the portal redirects back to email verification.
9. To test expiry, wait longer than five minutes before entering the code. Click Resend OTP; the old code is replaced.

**TPO:** Public TPO registration is intentionally prohibited. Existing verified ACTIVE TPO accounts can sign in. If the team needs a new TPO demo account, an authorized database administrator should first verify the intended staff account and assign its role in the local demo database; no public signup or role-switching bypass was added.

## 5. How authentication works (viva)

- Registration normalizes email, validates fields and checks duplicates. The password is stored with BCrypt, never as plaintext.
- A cryptographically secure random 6-digit OTP is generated and BCrypt-hashed before database storage. Its lifetime is five minutes.
- Spring's JavaMailSender submits the OTP to Gmail SMTP on port 587 with STARTTLS. The email is not simulated or printed to logs.
- Verification requires email, registration password and correct OTP. It checks account state, expiry and failed attempts. After five failures the user must request another OTP.
- Resend requires the original account password, has a one-minute cooldown and limits the account to five emails per one-hour window (including the first registration email). Database row locking prevents simultaneous verification or resend races.
- Only verified, ACTIVE accounts can log in. Spring Security uses a server-side session and an HttpOnly cookie; the session ID changes at login. POST requests require a CSRF token. Reload checks the current session and Logout invalidates it.
- The controller sends only user ID, name, email and role to the authenticated frontend; no password hash or OTP hash is returned.
- Email sending errors return a readable error and roll back registration/resend changes.

### API contracts

React calls these endpoints through the Vite proxy. For Postman or other clients, first GET /api/auth/csrf, keep the JSESSIONID cookie, and include the returned token using the returned headerName on POST requests.

| Method | Endpoint | JSON body |
|---|---|---|
| GET | /api/auth/csrf | None |
| POST | /api/auth/register | name, email, password, role (STUDENT or RECRUITER) |
| POST | /api/auth/verify-email | email, password, otp (six-character string) |
| POST | /api/auth/resend-otp | email, password |
| POST | /api/auth/login | email, password |
| GET | /api/auth/me | None (authenticated cookie) |
| POST | /api/auth/logout | Empty object (CSRF header) |

This deliberately replaces the old /verify-email query parameters with a JSON request body, so sensitive values are not put in URLs.

### Files to review with your team

- `src/Auth.jsx`: register, verify, resend and login screens.
- `src/authApi.js`: API client and CSRF header.
- `src/App.jsx`: session restoration, real logout, database-assigned dashboard role.
- `src/index.css` and `vite.config.js`: authentication UI and local proxy.
- Backend `controller/AuthController.java`: HTTP endpoints.
- Backend `ServiceImpl/UserServiceImpl.java`: registration, hashing, email, OTP rules and login.
- Backend `entity/User.java` and `repository/UserRepository.java`: database fields and row locking.
- Backend `dto/` and `exception/`: request validation and API errors.
- Backend `config/SecurityConfig.java`: Spring Security session and CSRF protection.
- Backend `src/main/resources/application.properties`: environment-variable configuration.

## 6. Tests

From the frontend root:

```bash
npm ci
npm run lint
npm run build
node --test src/authApi.test.js
```

From `AcademiaPortal(backend)`:

```bash
bash mvnw test
```

Backend integration tests use a private H2 in-memory test database and an in-memory test mail sender. They check registration, pending login, valid/invalid/expired OTP, resend cooldown, session, logout, TPO restriction, CSRF and email rollback without sending real mail. Your final physical-device/inbox test still requires PostgreSQL and Gmail configuration.

Validation performed on this update: React production build and ESLint passed, all 3 frontend API-client tests passed, and all 6 Spring Boot integration tests passed (Java 21 runtime, with source/target 17 compiler flags for the limited execution environment). Actual PostgreSQL connectivity and Gmail SMTP delivery must be tested locally; the tests do not access your team's database or send mail.

### Current scope

This is a working authentication integration for your team's project, not a complete production security system. The existing dashboard internship, applicant and profile examples remain frontend sample data; they are not yet real database-driven business features. This update does not add forgot-password or Google OAuth. Before a public launch, add broader login/registration abuse prevention, account recovery, explicit server-side role authorization for all future business endpoints, production HTTPS (`SESSION_COOKIE_SECURE=true`), approved database migrations, and more robust asynchronous email delivery. Publicly registered recruiter email verification proves mailbox access, not company identity.

## 7. Merge safely into your team's GitHub project

This ZIP has no .git directory, so it does not replace your existing Git clone. Before copying changes, ask your team to commit any ongoing work.

In your existing Academia Git clone:

```bash
git checkout main
git pull origin main
git checkout -b feature/email-verification
```

Compare the updated project files to your clone and copy the intended files only; resolve newer teammate changes rather than overwriting them. Be sure the configuration no longer contains the exposed credentials.

```bash
git status
git diff
git add src vite.config.js .gitignore README.md EMAIL_VERIFICATION_SETUP.md "AcademiaPortal(backend)"
git diff --cached
git commit -m "Integrate secure email OTP verification and session login"
git push -u origin feature/email-verification
```

Open a pull request into main after your team reviews and tests it. Do not force push or commit environment variables/passwords.
