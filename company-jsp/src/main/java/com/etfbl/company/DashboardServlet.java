package com.etfbl.company;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@WebServlet({"/", "/dashboard"})
public class DashboardServlet extends BaseServlet {
    @Override protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            long companyId = companyId(request);
            List<Map<String, Object>> listings = arrayOrEmpty(api.get("/api/internships/company/" + companyId, token(request)));
            List<Map<String, Object>> applications = arrayOrEmpty(api.get("/api/applications/company/" + companyId, token(request)));
            request.setAttribute("listings", listings); request.setAttribute("applications", applications);
            request.setAttribute("pendingCount", applications.stream().filter(item -> "PENDING".equals(item.get("status"))).count());
            page(request, response, "dashboard");
        } catch (ApiClient.ApiException exception) { failure(request, response, exception, "/dashboard");
        } catch (Exception exception) { throw new IOException(exception); }
    }
}
