# Development seed data

Start the backend with the `dev` Spring profile to seed data automatically:

```bash
SPRING_PROFILES_ACTIVE=dev ./mvnw spring-boot:run
```

To use Docker with the development data, set `SPRING_PROFILES_ACTIVE=docker,dev` in `.env` before starting Compose.

The seeder is idempotent: it creates missing records only, so restarts do not duplicate the data.

| Role | Email | Password |
|---|---|---|
| Faculty | `faculty@internships.local` | `DevPassword123!` |
| Company | `company@internships.local` | `DevPassword123!` |
| Student | `student@internships.local` | `DevPassword123!` |

It also creates Java, Spring Boot, and React technologies plus two active internships for TechNova d.o.o.
