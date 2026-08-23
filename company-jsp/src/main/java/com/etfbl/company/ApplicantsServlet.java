package com.etfbl.company;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Map;

@WebServlet("/applicants")
public class ApplicantsServlet extends BaseServlet {
    @Override protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try { request.setAttribute("applications", arrayOrEmpty(api.get("/api/applications/company/" + companyId(request), token(request)))); page(request, response, "applicants");
        } catch (ApiClient.ApiException exception) { failure(request, response, exception, "/applicants"); } catch (Exception exception) { throw new IOException(exception); }
    }
    @Override protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            String id = required(request, "id"), action = request.getParameter("action");
            if ("accept".equals(action)) { api.patch("/api/applications/" + id + "/accept", token(request), null); flash(request, "success", "Applicant accepted."); }
            else if ("reject".equals(action)) { api.patch("/api/applications/" + id + "/reject", token(request), null); flash(request, "success", "Applicant declined."); }
            else if ("feedback".equals(action)) { api.post("/api/company-feedback", token(request), Map.of("applicationId", Long.parseLong(id), "comment", required(request, "comment"))); flash(request, "success", "Intern feedback recorded."); }
            response.sendRedirect(request.getContextPath() + "/applicants");
        } catch (IllegalArgumentException exception) { flash(request, "danger", exception.getMessage()); response.sendRedirect(request.getContextPath() + "/applicants");
        } catch (ApiClient.ApiException exception) { failure(request, response, exception, "/applicants"); }
    }
    private String required(HttpServletRequest request, String name) { String value = request.getParameter(name); if (value == null || value.isBlank()) throw new IllegalArgumentException("Complete all required fields."); if ("id".equals(name) && !value.matches("\\d+")) throw new IllegalArgumentException("Invalid application."); return value.trim(); }
}
