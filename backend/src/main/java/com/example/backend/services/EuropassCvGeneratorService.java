package com.example.backend.services;

import com.example.backend.exceptions.ExternalServiceException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
@RequiredArgsConstructor
public class EuropassCvGeneratorService {

    private final RestClient.Builder restClientBuilder;

    @Value("${europass.pdf-url}")
    private String europassPdfUrl;

    public byte[] generatePdf(String europassJson) {
        try {
            return restClientBuilder.build()
                    .post()
                    .uri(europassPdfUrl)
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_PDF)
                    .body(europassJson)
                    .retrieve()
                    .body(byte[].class);
        }  catch (Exception ex) {
        ex.printStackTrace();
        throw new ExternalServiceException(
                "Failed to generate Europass CV PDF: " + ex.getClass().getSimpleName() + " - " + ex.getMessage()
        );
    }
    }
}