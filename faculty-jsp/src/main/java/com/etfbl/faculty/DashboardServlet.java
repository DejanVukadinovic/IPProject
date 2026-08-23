package com.etfbl.faculty;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet({"/", "/dashboard"})
public class DashboardServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            request.setAttribute("companies", arrayOrEmpty(api.get("/api/companies", token(request))));
            request.setAttribute("students", arrayOrEmpty(api.get("/api/students", token(request))));
            request.setAttribute("internships", arrayOrEmpty(api.get("/api/internships", token(request))));
            page(request, response, "dashboard");
        } catch (ApiClient.ApiException exception) {
            failure(request, response, exception, "/dashboard");
        } catch (Exception exception) {
            throw new IOException(exception);
        }
    }
}
