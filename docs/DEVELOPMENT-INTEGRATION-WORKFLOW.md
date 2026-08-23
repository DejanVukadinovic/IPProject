# Development and integration workflow

This workflow turns the project brief into an incremental delivery process. Keep each phase working before moving to the next one.

## 1. Start a seeded development environment

Enable the Docker and development Spring profiles in `.env`:

```env
SPRING_PROFILES_ACTIVE=docker,dev
```

Start the stack:

```bash
docker compose up -d --build
docker compose ps
curl http://localhost:8080/api/health
```

The `dev` profile seeds the following accounts. These passwords are development-only.

| Role | Email | Password |
|---|---|---|
| Faculty | `faculty@internships.local` | `DevPassword123!` |
| Company | `company@internships.local` | `DevPassword123!` |
| Student | `student@internships.local` | `DevPassword123!` |

If a clean database is required, stop the stack and remove the PostgreSQL volume before starting it again. Do this only when test data can be discarded.

## 2. API integration gate

Before frontend work, verify the backend contract:

```bash
cd backend
./mvnw test
```

Import the collections from `backend/postman/` into Postman:

1. Run `Authentication-API` using a seeded account to capture a Bearer token.
2. Use the token in the remaining collection requests.
3. Run the required role scenarios below.

Every API change should include:

- request validation and a standard error response;
- a service test for the business rule;
- a controller test for request mapping/status codes;
- a Postman request when the endpoint is used by a UI;
- `./mvnw test` passing before integration.

## 3. Role-by-role integration order

Implement and test consumers in this order. It minimizes blocked work because each later role depends on data produced by an earlier one.

```mermaid
flowchart LR
  F[Faculty: users and companies] --> C[Company: internships]
  C --> S[Student: CV and applications]
  S --> C2[Company: accept/reject and feedback]
  C2 --> S2[Student: diary]
  S2 --> F2[Faculty: monitoring and grades]
  S --> AI[AI recommendations]
```

### Faculty JSP application

1. Sign in as faculty.
2. Create/activate/deactivate company accounts.
3. Import students from CSV and verify duplicate handling.
4. Review internships, diary entries, feedback, and grades.

### Company JSP application

1. Sign in as company.
2. Create, update, deactivate, and search internships.
3. Review applicant CV data and request a signed CV download URL.
4. Accept/reject applications, then add feedback for accepted applications.

### Student React/Angular application

1. Sign in as student.
2. Create a Europass CV, optionally upload a photo, and verify the generated PDF URL.
3. Search/filter available internships by company and technology.
4. Apply once per internship and display application status.
5. Display at most five AI recommendations as cards.
6. Create and edit weekly diary entries only after acceptance.

## 4. Required end-to-end scenarios

Run these scenarios before each demo or submission:

| Scenario | Expected result |
|---|---|
| Student login | JWT is issued; `/api/auth/me` returns `STUDENT` |
| Faculty creates a company | Company can log in only while active |
| Company publishes an internship | It appears in the student available-practices view and RSS feed |
| Student applies | Duplicate application is rejected |
| Company accepts | Student can create diary entries |
| Company requests CV | API returns a time-limited signed MinIO URL |
| Faculty grades student | Grade is linked to the intended student/application |
| AI recommendation request | Results are ranked, scored 0-1, and limited to five |

## 5. Integration rules

- The backend is the only component permitted to access PostgreSQL and MinIO credentials.
- UIs communicate with the backend through REST endpoints only.
- Send JWTs as `Authorization: Bearer <token>`.
- Do not expose password hashes, MinIO credentials, or a permanent object URL to a UI.
- Keep environment-specific values in `.env` or deployment secrets; do not commit production credentials.
- Keep every list searchable and use pagination or virtual scrolling in its UI consumer.

## 6. Submission gate

Before submission, confirm:

- all three applications use the same database and backend contract;
- all role flows above work with seeded/test data;
- the database contains no stored procedures, functions, or triggers;
- API, unit, controller, and integration checks pass;
- the ER/data model, setup instructions, test data, and Postman collections are included.
