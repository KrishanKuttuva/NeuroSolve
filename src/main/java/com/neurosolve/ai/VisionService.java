
package com.neurosolve.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Base64;

@Service
public class VisionService {

    private static final String OLLAMA_URL =
            "http://localhost:11434/api/generate";

    private static final String MODEL =
            "qwen2.5vl:3b";

    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public VisionService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;

        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(20))
                .build();
    }

    public String analyzeImage(byte[] imageBytes) {

        try {
            String encodedImage =
                    Base64.getEncoder().encodeToString(imageBytes);

            ObjectNode requestBody =
                    objectMapper.createObjectNode();

            requestBody.put("model", MODEL);

            requestBody.put("stream", false);

            requestBody.put("prompt", """
                    You are a mathematical problem extraction assistant.

                    Carefully inspect the supplied image.

                    Your task is to identify and transcribe the mathematical
                    problem exactly as it appears.

                    Rules:
                    1. Extract mathematical expressions, equations,
                       numbers, symbols, and instructions.
                    2. Preserve mathematical notation.
                    3. Do not solve the problem.
                    4. Do not invent missing symbols or numbers.
                    5. If part of the image is unreadable, explicitly
                       identify the unreadable portion.
                    6. If there is no mathematical problem, say so.
                    7. Return only the extracted problem as plain text.
                    """);

            ArrayNode images = requestBody.putArray("images");
            images.add(encodedImage);

            String requestJson =
                    objectMapper.writeValueAsString(requestBody);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(OLLAMA_URL))
                    .timeout(Duration.ofSeconds(180))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestJson))
                    .build();

            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() != 200) {
                throw new RuntimeException(
                        "Ollama vision request failed: "
                                + response.body()
                );
            }

            JsonNode responseJson =
                    objectMapper.readTree(response.body());

            String extractedText =
                    responseJson.path("response").asText("");

            if (extractedText.isBlank()) {
                throw new RuntimeException(
                        "The vision model could not extract a problem."
                );
            }

            return extractedText.trim();

        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();

            throw new RuntimeException(
                    "Image analysis was interrupted.",
                    exception
            );

        } catch (Exception exception) {
            throw new RuntimeException(
                    "Image analysis failed: " + exception.getMessage(),
                    exception
            );
        }
    }
}
