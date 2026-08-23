package com.etfbl.faculty;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Map;
import java.util.List;

@WebServlet("/progress")
public class ProgressServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            List<Map<String, Object>> students = arrayOrEmpty(api.get("/api/students", token(request)));
            request.setAttribute("students", students);
            String studentId = request.getParameter("studentId");
            if (studentId != null && studentId.matches("\\d+")) {
                request.setAttribute("selectedStudentId", studentId);
                request.setAttribute("diaryEntries", arrayOrEmpty(api.get("/api/diary/student/" + studentId, token(request))));
                request.setAttribute("grades", arrayOrEmpty(api.get("/api/faculty-grades/student/" + studentId, token(request))));
                request.setAttribute("feedback", arrayOrEmpty(api.get("/api/company-feedback/student/" + studentId, token(request))));
            }
            page(request, response, "progress");
        } catch (ApiClient.ApiException exception) {
            failure(request, response, exception, "/progress");
        } catch (Exception exception) {
            throw new IOException(exception);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            String studentId = request.getParameter("studentId");
            String grade = request.getParameter("grade");
            if (studentId == null || !studentId.matches("\\d+") || grade == null || grade.isBlank()) {
                throw new IllegalArgumentException("Select a student and enter a grade.");
            }
            String comment = request.getParameter("comment");
            api.post("/api/faculty-grades", token(request), Map.of(
                    "studentId", Long.parseLong(studentId), "grade", grade.trim(),
                    "comment", comment == null ? "" : comment.trim()));
            flash(request, "success", "Faculty grade recorded.");
            response.sendRedirect(request.getContextPath() + "/progress?studentId=" + studentId);
        } catch (IllegalArgumentException exception) {
            flash(request, "danger", exception.getMessage());
            response.sendRedirect(request.getContextPath() + "/progress");
        } catch (ApiClient.ApiException exception) {
            failure(request, response, exception, "/progress");
        }
    }
}
