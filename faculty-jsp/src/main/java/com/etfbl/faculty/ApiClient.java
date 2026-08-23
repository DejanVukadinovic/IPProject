package com.etfbl.faculty;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.List;
import java.util.Collections;

public class ApiClient {
    private final String baseUrl;
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8))
            .build();
    private final ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();

    public ApiClient(String baseUrl) {
        this.baseUrl = baseUrl.replaceAll("/+$", "");
    }

    public JsonNode get(String path, String token) throws ApiException {
        return execute("GET", path, token, null);
    }

    public JsonNode post(String path, String token, Object body) throws ApiException {
        return execute("POST", path, token, body);
    }

    public JsonNode put(String path, String token, Object body) throws ApiException {
        return execute("PUT", path, token, body);
    }

    public JsonNode patch(String path, String token, Object body) throws ApiException {
        return execute("PATCH", path, token, body);
    }

    public JsonNode uploadCsv(String path, String token, byte[] content, String filename) throws ApiException {
        String boundary = "FacultyPortalBoundary" + System.nanoTime();
        String prefix = "--" + boundary + "\r\n"
                + "Content-Disposition: form-data; name=\"file\"; filename=\"" + filename.replace("\"", "") + "\"\r\n"
                + "Content-Type: text/csv\r\n\r\n";
        String suffix = "\r\n--" + boundary + "--\r\n";
        byte[] requestBytes = new byte[prefix.getBytes(StandardCharsets.UTF_8).length + content.length
                + suffix.getBytes(StandardCharsets.UTF_8).length];
        System.arraycopy(prefix.getBytes(StandardCharsets.UTF_8), 0, requestBytes, 0, prefix.getBytes(StandardCharsets.UTF_8).length);
        System.arraycopy(content, 0, requestBytes, prefix.getBytes(StandardCharsets.UTF_8).length, content.length);
        System.arraycopy(suffix.getBytes(StandardCharsets.UTF_8), 0, requestBytes,
                prefix.getBytes(StandardCharsets.UTF_8).length + content.length, suffix.getBytes(StandardCharsets.UTF_8).length);
        return executeRaw("POST", path, token, HttpRequest.BodyPublishers.ofByteArray(requestBytes),
                "multipart/form-data; boundary=" + boundary);
    }

    public ObjectNode object() {
        return mapper.createObjectNode();
    }

    /** Converts API JSON arrays into JSP-friendly Java collections. */
    public List<Map<String, Object>> asList(JsonNode node) {
        if (node == null || !node.isArray()) return Collections.emptyList();
        return mapper.convertValue(node, new TypeReference<List<Map<String, Object>>>() {});
    }

    private JsonNode execute(String method, String path, String token, Object body) throws ApiException {
        try {
            HttpRequest.BodyPublisher publisher = body == null
                    ? HttpRequest.BodyPublishers.noBody()
                    : HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body), StandardCharsets.UTF_8);
            return executeRaw(method, path, token, publisher, "application/json");
        } catch (IOException exception) {
            throw new ApiException(500, "Could not prepare the API request.");
        }
    }

    private JsonNode executeRaw(String method, String path, String token, HttpRequest.BodyPublisher publisher,
                                String contentType) throws ApiException {
        try {
            HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                    .timeout(Duration.ofSeconds(15))
                    .header("Accept", "application/json")
                    .header("Content-Type", contentType)
                    .method(method, publisher);
            if (token != null && !token.isBlank()) {
                request.header("Authorization", "Bearer " + token);
            }
            HttpResponse<String> response = httpClient.send(request.build(), HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400) {
                throw new ApiException(response.statusCode(), readableError(response.body()));
            }
            return response.body().isBlank() ? mapper.nullNode() : mapper.readTree(response.body());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new ApiException(503, "The API request was interrupted.");
        } catch (IOException exception) {
            throw new ApiException(503, "The backend API is unavailable. Start it and try again.");
        }
    }

    private String readableError(String body) {
        try {
            JsonNode node = mapper.readTree(body);
            for (String field : new String[]{"message", "error", "detail"}) {
                if (node.hasNonNull(field)) return node.get(field).asText();
            }
        } catch (IOException ignored) {
            // The server might return a plain-text error response.
        }
        return body == null || body.isBlank() ? "The API rejected this request." : body;
    }

    public static class ApiException extends Exception {
        private final int status;
        public ApiException(int status, String message) {
            super(message);
            this.status = status;
        }
        public int status() {
            return status;
        }
    }
}
