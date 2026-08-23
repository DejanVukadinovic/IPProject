package com.example.backend.controllers;

import com.example.backend.entities.Application;
import com.example.backend.enums.ApplicationStatus;
import com.example.backend.services.ApplicationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ApplicationController.class)
class ApplicationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ApplicationService applicationService;

    @Test
    void applyDelegatesStudentAndInternshipIds() throws Exception {
        when(applicationService.apply(1L, 2L)).thenReturn(
                Application.builder().id(3L).status(ApplicationStatus.PENDING).build()
        );

        mockMvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentId\":1,\"internshipId\":2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.status").value("PENDING"));

        verify(applicationService).apply(1L, 2L);
    }

    @Test
    void applyRejectsMissingRequiredIds() throws Exception {
        mockMvc.perform(post("/api/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"));
    }

    @Test
    void acceptDelegatesPathVariable() throws Exception {
        when(applicationService.accept(3L)).thenReturn(
                Application.builder().id(3L).status(ApplicationStatus.ACCEPTED).build()
        );

        mockMvc.perform(patch("/api/applications/3/accept"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"));

        verify(applicationService).accept(3L);
    }
}
