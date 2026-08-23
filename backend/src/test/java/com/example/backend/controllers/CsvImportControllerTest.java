package com.example.backend.controllers;

import com.example.backend.dtos.CsvImportResult;
import com.example.backend.services.CsvImportService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CsvImportController.class)
class CsvImportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CsvImportService csvImportService;

    @Test
    void importStudentsAcceptsMultipartFileAndReturnsSummary() throws Exception {
        when(csvImportService.importStudents(any())).thenReturn(new CsvImportResult(2, 1));
        MockMultipartFile file = new MockMultipartFile("file", "students.csv", "text/csv", "email,password".getBytes());

        mockMvc.perform(multipart("/api/import/students").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.created").value(2))
                .andExpect(jsonPath("$.skipped").value(1));
    }

    @Test
    void importStudentsRejectsRequestWithoutFile() throws Exception {
        mockMvc.perform(multipart("/api/import/students"))
                .andExpect(status().isBadRequest());
    }
}
