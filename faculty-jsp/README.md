# Faculty JSP portal

A Jakarta Servlet/JSP M2 application for faculty coordinators of the internship system.

## Included workflows

- Faculty-only login backed by the Spring Boot JWT endpoint
- Company search, creation, editing, activation, and deactivation
- Student search, creation, editing, deactivation, and CSV import
- Internship listing overview and deactivation
- Student work-diary and company-feedback review
- Faculty grade recording

## Run locally

1. Start the backend from the repository root with `./dev-up.sh`.
2. Build the faculty application:

   ```bash
   ./backend/mvnw -f faculty-jsp/pom.xml package
   ```

3. Deploy `faculty-jsp/target/faculty-jsp.war` to a Jakarta-compatible servlet container such as Tomcat 10.1+.
4. Open `http://localhost:8081/faculty-jsp/login` when Tomcat is running on port 8081.

The app calls the backend at `http://localhost:8080` by default. Change the `apiBaseUrl` context parameter in `src/main/webapp/WEB-INF/web.xml` for another environment.

With the development profile enabled, use:

- Email: `faculty@internships.local`
- Password: `DevPassword123!`
