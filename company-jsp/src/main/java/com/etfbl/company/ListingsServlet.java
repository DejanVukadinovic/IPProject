package com.etfbl.company;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

@WebServlet("/listings")
public class ListingsServlet extends BaseServlet {
    @Override protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try { request.setAttribute("listings", arrayOrEmpty(api.get("/api/internships/company/" + companyId(request), token(request)))); request.setAttribute("technologies", arrayOrEmpty(api.get("/api/technologies", token(request)))); page(request, response, "listings");
        } catch (ApiClient.ApiException exception) { failure(request, response, exception, "/listings"); } catch (Exception exception) { throw new IOException(exception); }
    }
    @Override protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String action = request.getParameter("action");
        try {
            if ("deactivate".equals(action)) { api.patch("/api/internships/" + id(request) + "/deactivate", token(request), null); flash(request, "success", "Internship listing deactivated."); }
            else if ("create".equals(action) || "update".equals(action)) {
                Map<String, Object> body = listingPayload(request);
                if ("create".equals(action)) { body.put("companyId", companyId(request)); api.post("/api/internships", token(request), body); flash(request, "success", "Internship listing published."); }
                else { api.put("/api/internships/" + id(request), token(request), body); flash(request, "success", "Internship listing updated."); }
            }
            response.sendRedirect(request.getContextPath() + "/listings");
        } catch (IllegalArgumentException exception) { flash(request, "danger", exception.getMessage()); response.sendRedirect(request.getContextPath() + "/listings");
        } catch (ApiClient.ApiException exception) { failure(request, response, exception, "/listings"); }
    }
    private Map<String, Object> listingPayload(HttpServletRequest request) {
        Map<String, Object> body = new LinkedHashMap<>(); body.put("title", required(request, "title")); body.put("description", required(request, "description"));
        body.put("conditionsText", optional(request, "conditionsText")); body.put("startDate", optionalDate(request, "startDate")); body.put("endDate", optionalDate(request, "endDate"));
        ArrayList<Long> technologies = new ArrayList<>(); String[] values = request.getParameterValues("technologyIds"); if (values != null) for (String value : values) { if (!value.matches("\\d+")) throw new IllegalArgumentException("Invalid technology selected."); technologies.add(Long.parseLong(value)); } body.put("technologyIds", technologies); return body;
    }
    private String id(HttpServletRequest request) { String value = request.getParameter("id"); if (value == null || !value.matches("\\d+")) throw new IllegalArgumentException("Invalid internship listing."); return value; }
    private String required(HttpServletRequest request, String name) { String value = optional(request, name); if (value == null) throw new IllegalArgumentException("Complete all required fields."); return value; }
    private String optional(HttpServletRequest request, String name) { String value = request.getParameter(name); return value == null || value.isBlank() ? null : value.trim(); }
    private String optionalDate(HttpServletRequest request, String name) { String value = optional(request, name); if (value == null) return null; try { return LocalDate.parse(value).toString(); } catch (Exception exception) { throw new IllegalArgumentException("Enter a valid date."); } }
}
