package com.etfbl.company;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class ApiClient {
    private final String baseUrl;
    private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();
    private final ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();

    public ApiClient(String baseUrl) { this.baseUrl = baseUrl.replaceAll("/+$", ""); }
    public JsonNode get(String path, String token) throws ApiException { return execute("GET", path, token, null); }
    public JsonNode post(String path, String token, Object body) throws ApiException { return execute("POST", path, token, body); }
    public JsonNode put(String path, String token, Object body) throws ApiException { return execute("PUT", path, token, body); }
    public JsonNode patch(String path, String token, Object body) throws ApiException { return execute("PATCH", path, token, body); }
    public List<Map<String, Object>> asList(JsonNode node) { return node == null || !node.isArray() ? Collections.emptyList() : mapper.convertValue(node, new TypeReference<List<Map<String, Object>>>() {}); }

    private JsonNode execute(String method, String path, String token, Object body) throws ApiException {
        try {
            HttpRequest.BodyPublisher publisher = body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body), StandardCharsets.UTF_8);
            HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(baseUrl + path)).timeout(Duration.ofSeconds(15)).header("Accept", "application/json").header("Content-Type", "application/json").method(method, publisher);
            if (token != null && !token.isBlank()) request.header("Authorization", "Bearer " + token);
            HttpResponse<String> response = httpClient.send(request.build(), HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400) throw new ApiException(response.statusCode(), readableError(response.body()));
            return response.body().isBlank() ? mapper.nullNode() : mapper.readTree(response.body());
        } catch (InterruptedException exception) { Thread.currentThread().interrupt(); throw new ApiException(503, "The API request was interrupted.");
        } catch (IOException exception) { throw new ApiException(503, "The backend API is unavailable. Start it and try again."); }
    }
    private String readableError(String body) {
        try { JsonNode node = mapper.readTree(body); for (String field : new String[]{"message", "error", "detail"}) if (node.hasNonNull(field)) return node.get(field).asText(); }
        catch (IOException ignored) { }
        return body == null || body.isBlank() ? "The API rejected this request." : body;
    }
    public static class ApiException extends Exception { private final int status; public ApiException(int status, String message) { super(message); this.status = status; } public int status() { return status; } }
}
