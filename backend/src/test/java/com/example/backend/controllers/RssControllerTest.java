package com.example.backend.controllers;

import com.example.backend.entities.Company;
import com.example.backend.entities.Internship;
import com.example.backend.services.InternshipService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.xpath;

@WebMvcTest(RssController.class)
class RssControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InternshipService internshipService;

    @Test
    void internshipFeedProducesEscapedRssXml() throws Exception {
        when(internshipService.findActive()).thenReturn(List.of(
                Internship.builder()
                        .id(7L)
                        .title("Java & Spring")
                        .description("Build <APIs>")
                        .company(Company.builder().name("Example & Co").build())
                        .createdAt(LocalDateTime.of(2026, 7, 25, 10, 0))
                        .build()
        ));

        mockMvc.perform(get("/api/rss/internships"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/xml"))
                .andExpect(xpath("/rss/channel/item/title").string("Java & Spring"))
                .andExpect(xpath("/rss/channel/item/description").string("Example & Co - Build <APIs>"))
                .andExpect(xpath("/rss/channel/item/guid").string("internship-7"));
    }
}
