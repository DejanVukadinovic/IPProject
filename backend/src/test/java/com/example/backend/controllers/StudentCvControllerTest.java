package com.example.backend.controllers;

import com.example.backend.services.StudentCvService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StudentCvController.class)
class StudentCvControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudentCvService studentCvService;

    @Test
    void downloadPdfReturnsSignedUrl() throws Exception {
        when(studentCvService.createPdfDownloadUrl(3L))
                .thenReturn("https://storage.example/cv.pdf?X-Amz-Signature=signature");

        mockMvc.perform(get("/api/cvs/3/pdf"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.downloadUrl")
                        .value("https://storage.example/cv.pdf?X-Amz-Signature=signature"));
    }
}
