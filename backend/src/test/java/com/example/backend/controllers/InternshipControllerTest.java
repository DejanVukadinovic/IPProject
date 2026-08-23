package com.example.backend.controllers;

import com.example.backend.entities.Internship;
import com.example.backend.services.InternshipService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Set;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(InternshipController.class)
class InternshipControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InternshipService internshipService;

    @Test
    void createMapsRequestToService() throws Exception {
        when(internshipService.create(eq(3L), eq("Backend intern"), eq("Build APIs"),
                eq("Remote"), eq(LocalDate.of(2026, 8, 1)), eq(LocalDate.of(2026, 9, 1)),
                eq(Set.of(1L, 2L))))
                .thenReturn(Internship.builder().id(8L).title("Backend intern").description("Build APIs").build());

        mockMvc.perform(post("/api/internships")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"companyId":3,"title":"Backend intern","description":"Build APIs",
                                 "conditionsText":"Remote","startDate":"2026-08-01","endDate":"2026-09-01",
                                 "technologyIds":[1,2]}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(8))
                .andExpect(jsonPath("$.title").value("Backend intern"));

        verify(internshipService).create(3L, "Backend intern", "Build APIs", "Remote",
                LocalDate.of(2026, 8, 1), LocalDate.of(2026, 9, 1), Set.of(1L, 2L));
    }

    @Test
    void createRejectsMissingTitleAndDescription() throws Exception {
        mockMvc.perform(post("/api/internships")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"companyId\":3}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"));
    }
}
