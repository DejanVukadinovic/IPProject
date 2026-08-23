package com.example.backend.controllers;

import com.example.backend.entities.WorkDiaryEntry;
import com.example.backend.services.WorkDiaryEntryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(WorkDiaryEntryController.class)
class WorkDiaryEntryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WorkDiaryEntryService workDiaryEntryService;

    @Test
    void updateMapsRequestToService() throws Exception {
        when(workDiaryEntryService.update(4L, LocalDate.of(2026, 7, 6), "Updated work"))
                .thenReturn(WorkDiaryEntry.builder().id(4L).weekStartDate(LocalDate.of(2026, 7, 6)).activities("Updated work").build());

        mockMvc.perform(put("/api/diary/4")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"weekStartDate\":\"2026-07-06\",\"activities\":\"Updated work\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activities").value("Updated work"));

        verify(workDiaryEntryService).update(4L, LocalDate.of(2026, 7, 6), "Updated work");
    }

    @Test
    void deleteDelegatesToService() throws Exception {
        mockMvc.perform(delete("/api/diary/4"))
                .andExpect(status().isOk());

        verify(workDiaryEntryService).delete(4L);
    }
}
