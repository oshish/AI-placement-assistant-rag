package com.placement.assistant.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.placement.assistant.model.ChatResponse;
import com.placement.assistant.model.MessageItem;
import com.placement.assistant.model.QuestionDocument;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.*;

@Service
public class GeminiService {

    private static final Logger logger = LoggerFactory.getLogger(GeminiService.class);

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    @Value("${gemini.api.key:}")
    private String apiKey;

    @Value("${gemini.model.name:gemini-3.5-flash}")
    private String modelName;

    public boolean isConfigured() {
        return apiKey != null && !apiKey.trim().isBlank();
    }

    public String getModelName() {
        return modelName;
    }

    public ChatResponse generateResponse(
            String query,
            List<QuestionDocument> retrievedQuestions,
            List<MessageItem> history
    ) {
        if (!isConfigured()) {
            String fallback = "**Gemini API Key is not configured.**\n\n"
                    + "To enable AI answer generation, please set `GEMINI_API_KEY` in your `.env` or application properties.\n\n"
                    + "However, our retrieval system successfully located **" + retrievedQuestions.size()
                    + "** relevant questions from your local placement dataset. You can inspect the retrieved questions below or in the Question Library!";

            return new ChatResponse(query, fallback, retrievedQuestions, "fallback", retrievedQuestions.size());
        }

        String contextStr = formatContext(retrievedQuestions);
        String prompt = buildSystemInstruction()
                + "\n\n--- CONTEXT ---\n" + contextStr
                + "\n\n--- USER QUERY ---\n" + query.trim()
                + "\n\n--- ASSISTANT RESPONSE ---";

        try {
            Map<String, Object> part = Map.of("text", prompt);
            Map<String, Object> contentObj = Map.of("parts", List.of(part));
            Map<String, Object> requestBody = Map.of("contents", List.of(contentObj));
            String jsonPayload = objectMapper.writeValueAsString(requestBody);

            List<String> candidateModels = new ArrayList<>();
            if (modelName != null && !modelName.isBlank()) {
                candidateModels.add(modelName.trim());
            }
            for (String fallbackModel : List.of("gemini-3.5-flash-lite", "gemini-3.1-flash-lite", "gemini-3-flash-preview")) {
                if (!candidateModels.contains(fallbackModel)) {
                    candidateModels.add(fallbackModel);
                }
            }

            String lastError = "";
            int lastStatus = 500;

            for (String currentModel : candidateModels) {
                String url = "https://generativelanguage.googleapis.com/v1beta/models/" + currentModel + ":generateContent?key=" + apiKey.trim();

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .header("Content-Type", "application/json")
                        .timeout(Duration.ofSeconds(30))
                        .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                        .build();

                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() == 200) {
                    JsonNode root = objectMapper.readTree(response.body());
                    JsonNode candidates = root.path("candidates");
                    if (candidates.isArray() && !candidates.isEmpty()) {
                        JsonNode textNode = candidates.get(0).path("content").path("parts").get(0).path("text");
                        String answer = textNode.asText("No text response generated.");
                        logger.info("Successfully generated grounded response using model: {}", currentModel);
                        return new ChatResponse(query, answer, retrievedQuestions, "rag", retrievedQuestions.size());
                    }
                }

                lastStatus = response.statusCode();
                lastError = response.body().replace(apiKey, "[REDACTED]");
                logger.warn("Model {} returned status {}. Attempting fallback if available.", currentModel, lastStatus);
            }

            logger.warn("All candidate Gemini models failed. Last status {}: {}", lastStatus, lastError);
            String fallbackMsg = "**Generation Notice:** All online generative models are currently busy (`" + lastError + "`).\n\n"
                    + "However, the placement assistant has retrieved **" + retrievedQuestions.size() + "** directly matched questions from your local database:";
            return new ChatResponse(query, fallbackMsg, retrievedQuestions, "fallback", retrievedQuestions.size());

        } catch (Exception e) {
            String err = e.getMessage() != null ? e.getMessage().replace(apiKey, "[REDACTED]") : "Unknown error";
            logger.error("Exception calling Gemini: {}", err);
            String fallbackMsg = "**Generation Error:** An error occurred while communicating with Gemini API: `" + err + "`\n\n"
                    + "The retrieval system still located **" + retrievedQuestions.size() + "** relevant questions from your dataset:";
            return new ChatResponse(query, fallbackMsg, retrievedQuestions, "fallback", retrievedQuestions.size());
        }
    }

    private String formatContext(List<QuestionDocument> retrieved) {
        if (retrieved == null || retrieved.isEmpty()) {
            return "No matching questions were found in the local placement dataset.";
        }
        StringBuilder sb = new StringBuilder("RETRIEVED DATASET QUESTIONS:\n");
        for (int i = 0; i < retrieved.size(); i++) {
            QuestionDocument q = retrieved.get(i);
            Map<String, Object> meta = q.metadata();
            sb.append("[").append(i + 1).append("] Question: \"").append(q.text()).append("\"\n")
              .append("    Source ID: ").append(q.id())
              .append(" | Company: ").append(meta.getOrDefault("company_name", "Unknown"))
              .append(" | Role: ").append(meta.getOrDefault("role_name", "Unknown"))
              .append(" | Batch: ").append(meta.getOrDefault("batch", "Unknown"))
              .append(" | Category: ").append(meta.getOrDefault("category", "General"))
              .append("\n\n");
        }
        return sb.toString();
    }

    private String buildSystemInstruction() {
        return "You are 'Your AI Placement Assistant' (UCS503P), an intelligent mentor for campus placements at "
                + "Thapar Institute of Engineering and Technology (TIET). You are helping students prepare for campus recruitment drives.\n"
                + "Strict Rules:\n"
                + "1. Grounding: Answer strictly using the provided RETRIEVED QUESTIONS context. Do not invent questions.\n"
                + "2. Clear Distinction: Clearly distinguish between theoretical explanations and actual questions from the placement dataset.\n"
                + "3. Source Attribution: When listing or citing questions from the evidence, include the company name, role, batch, and category.\n"
                + "4. Missing Data: If no retrieved evidence matches the user's specific company or concept, explicitly acknowledge that our current local dataset does not contain questions for it, then provide general guidance.\n"
                + "5. Formatting: Use clean Markdown with headers, bullet points, and code blocks where helpful.";
    }
}
