package com.example.backend.controllers;

import com.example.backend.entities.Internship;
import com.example.backend.services.InternshipService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/rss")
@RequiredArgsConstructor
public class RssController {

    private final InternshipService internshipService;

    @GetMapping(value = "/internships", produces = MediaType.APPLICATION_XML_VALUE)
    public String internshipFeed() {
        List<Internship> internships = internshipService.findActive();

        StringBuilder xml = new StringBuilder();

        xml.append("""
                <?xml version="1.0" encoding="UTF-8"?>
                <rss version="2.0">
                  <channel>
                    <title>Internship Listings</title>
                    <link>http://localhost:8080/api/internships</link>
                    <description>Latest active internship opportunities</description>
                """);

        for (Internship internship : internships) {
            xml.append("""
                    <item>
                      <title>%s</title>
                      <link>http://localhost:8080/api/internships/%d</link>
                      <description>%s</description>
                      <guid>internship-%d</guid>
                      <pubDate>%s</pubDate>
                    </item>
                    """.formatted(
                    escapeXml(internship.getTitle()),
                    internship.getId(),
                    escapeXml(buildDescription(internship)),
                    internship.getId(),
                    formatRssDate(internship)
            ));
        }

        xml.append("""
                  </channel>
                </rss>
                """);

        return xml.toString();
    }

    private String buildDescription(Internship internship) {
        String companyName = internship.getCompany() != null
                ? internship.getCompany().getName()
                : "Unknown company";

        return companyName + " - " + internship.getDescription();
    }

    private String formatRssDate(Internship internship) {
        if (internship.getCreatedAt() == null) {
            return DateTimeFormatter.RFC_1123_DATE_TIME.format(
                    java.time.ZonedDateTime.now(ZoneId.of("UTC"))
            );
        }

        return DateTimeFormatter.RFC_1123_DATE_TIME.format(
                internship.getCreatedAt().atZone(ZoneId.of("UTC"))
        );
    }

    private String escapeXml(String value) {
        if (value == null) {
            return "";
        }

        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}