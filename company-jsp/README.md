# Company JSP portal

A Jakarta Servlet/JSP application for internship partner companies.

## Included workflows

- Company-only login backed by the Spring Boot JWT endpoint
- Internship listing creation, editing, and deactivation
- Candidate application review and accept/reject decisions
- Feedback for accepted interns

## Run locally

1. Start the backend from the repository root with `./dev-up.sh`.
2. Build the app with `./backend/mvnw -f company-jsp/pom.xml package`.
3. Deploy `company-jsp/target/company-jsp.war` to Tomcat 10.1+.
4. Open `http://localhost:8081/company-jsp/login`.

The API base URL defaults to `http://localhost:8080`; change `apiBaseUrl` in `src/main/webapp/WEB-INF/web.xml` if needed.

With development seeding enabled, use `company@internships.local` / `DevPassword123!`.
