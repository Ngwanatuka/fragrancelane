package com.perfume.ecom.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.perfume.ecom.payload.AIProductDetailsResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/api/ai")
public class AIController {

    @Value("${gemini.api.key}")
    private String geminiApiKey;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newHttpClient();

    @PostMapping("/analyze-product")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> analyzeProduct(@RequestParam("image") MultipartFile image,
                                            @RequestParam("productName") String productName) {
        try {
            if (geminiApiKey == null || geminiApiKey.isEmpty()) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(Map.of("message", "Gemini API key is not configured"));
            }

            String base64Image = Base64.getEncoder().encodeToString(image.getBytes());
            String mimeType = image.getContentType();
            if (mimeType == null) {
                mimeType = "image/jpeg";
            }

            String prompt = "You are a perfume expert. Analyze this perfume bottle image and the name '" + productName + "'. " +
                    "Return ONLY a valid JSON object matching this exact structure, with no markdown formatting or extra text. " +
                    "Do your best to infer or guess the values based on the name and visual appearance if exact details aren't known. " +
                    "{\n" +
                    "  \"brand\": \"String\",\n" +
                    "  \"category\": \"String (Men, Women, or Unisex)\",\n" +
                    "  \"season\": \"String (SPRING, SUMMER, FALL, WINTER, ALL_SEASONS)\",\n" +
                    "  \"timeOfDay\": \"String (MORNING, DAYTIME, EVENING, NIGHT, ALL_DAY)\",\n" +
                    "  \"fragranceType\": \"String (e.g. Eau de Parfum)\",\n" +
                    "  \"scentTop\": \"String (comma separated)\",\n" +
                    "  \"scentHeart\": \"String (comma separated)\",\n" +
                    "  \"scentBase\": \"String (comma separated)\",\n" +
                    "  \"description\": \"String (an appealing paragraph)\",\n" +
                    "  \"mainAccords\": \"String (comma separated)\",\n" +
                    "  \"longevity\": \"String (e.g. 6-8 hours)\",\n" +
                    "  \"sillage\": \"String (e.g. Moderate)\",\n" +
                    "  \"bestOccasions\": \"String (comma separated)\",\n" +
                    "  \"whyYouLoveIt\": \"String (bullet points or short paragraph)\",\n" +
                    "  \"tags\": \"String (comma separated)\"\n" +
                    "}";

            Map<String, Object> requestBody = new HashMap<>();
            
            Map<String, Object> textPart = Map.of("text", prompt);
            Map<String, Object> inlineData = Map.of(
                    "mimeType", mimeType,
                    "data", base64Image
            );
            Map<String, Object> imagePart = Map.of("inlineData", inlineData);
            
            Map<String, Object> parts = Map.of("parts", List.of(textPart, imagePart));
            requestBody.put("contents", List.of(parts));
            
            Map<String, Object> generationConfig = Map.of("responseMimeType", "application/json");
            requestBody.put("generationConfig", generationConfig);

            String requestJson = objectMapper.writeValueAsString(requestBody);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=" + geminiApiKey))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestJson))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                return ResponseEntity.status(response.statusCode()).body(Map.of("error", "Failed to call Gemini API", "details", response.body()));
            }

            JsonNode rootNode = objectMapper.readTree(response.body());
            JsonNode textNode = rootNode.path("candidates").path(0).path("content").path("parts").path(0).path("text");
            
            if (textNode.isMissingNode()) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Invalid response from Gemini"));
            }

            String aiResponseJson = textNode.asText();
            AIProductDetailsResponse result = objectMapper.readValue(aiResponseJson, AIProductDetailsResponse.class);

            return ResponseEntity.ok(result);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "An error occurred during AI analysis", "error", e.getMessage()));
        }
    }
}
