package com.example.backend.services;

import com.example.backend.dtos.OllamaDtos.OllamaGenerateRequest;
import com.example.backend.dtos.OllamaDtos.OllamaGenerateResponse;
import com.example.backend.entities.AiRecommendation;
import com.example.backend.entities.Internship;
import com.example.backend.entities.Student;
import com.example.backend.exceptions.ExternalServiceException;
import com.example.backend.repositories.AiRecommendationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OllamaService {

    private final RestClient.Builder restClientBuilder;

    @Value("${ollama.base-url}")
    private String ollamaBaseUrl;

    @Value("${ollama.model}")
    private String ollamaModel;

    public String generate(String prompt) {
        try {
            OllamaGenerateResponse response = restClientBuilder.build()
                    .post()
                    .uri(ollamaBaseUrl + "/api/generate")
                    .body(new OllamaGenerateRequest(
                            ollamaModel,
                            prompt,
                            false
                    ))
                    .retrieve()
                    .body(OllamaGenerateResponse.class);

            if (response == null || response.response() == null || response.response().isBlank()) {
                throw new ExternalServiceException("Ollama returned an empty response");
            }

            return response.response();
        } catch (ExternalServiceException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ExternalServiceException("Failed to generate AI recommendations: " + ex.getMessage());
        }
    }





}