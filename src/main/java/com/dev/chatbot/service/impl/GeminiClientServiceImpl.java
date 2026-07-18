package com.dev.chatbot.service.ai.impl;

import com.dev.chatbot.service.ai.AiClientService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import java.util.List;
import java.util.Map;

@Service
public class GeminiClientServiceImpl implements AiClientService {

    @Value("${ai.gemini.api-key}")
    private String apiKey;

    @Value("${ai.gemini.url}")
    private String geminiUrl;

    private final RestClient restClient = RestClient.create();

    @Override
    public String generateAiResponse(String userPrompt) {
        try {
            // Building the nested JSON structure required by the Gemini API
            Map<String, Object> textMap = Map.of("text", userPrompt);
            Map<String, Object> partsMap = Map.of("parts", List.of(textMap));
            Map<String, Object> contentsMap = Map.of("contents", List.of(partsMap));

            // Execute the secure HTTP call
            Map<?, ?> response = restClient.post()
                    .uri(geminiUrl + "?key=" + apiKey)
                    .header("Content-Type", "application/json")
                    .body(contentsMap)
                    .retrieve()
                    .body(Map.class);

            // Parsing out the text from the response payload structure safely
            if (response != null && response.containsKey("candidates")) {
                List<?> candidates = (List<?>) response.get("candidates");
                if (!candidates.isEmpty()) {
                    Map<?, ?> firstCandidate = (Map<?, ?>) candidates.get(0);
                    Map<?, ?> content = (Map<?, ?>) firstCandidate.get("content");
                    List<?> parts = (List<?>) content.get("parts");
                    Map<?, ?> firstPart = (Map<?, ?>) parts.get(0);
                    return (String) firstPart.get("text");
                }
            }
            return "AI returned an empty response layout.";

        } catch (Exception e) {
            return "Error calling AI Engine: " + e.getMessage();
        }
    }
}