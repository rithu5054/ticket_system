package com.ticketsystem.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ticketsystem.entity.Sentiment;
import com.ticketsystem.entity.TicketCategory;
import com.ticketsystem.entity.TicketPriority;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Production LLM client calling an external AI provider (OpenAI / Gemini / OpenAI-compatible endpoint).
 * Parses structured JSON response into AIAnalysisResult.
 * Falls back safely to MockAIService if the API key is not configured or an API error occurs.
 */
@Primary
@Service("llmClientService")
public class LLMClientService implements AIService {

    private static final Logger log = LoggerFactory.getLogger(LLMClientService.class);

    private final MockAIService mockAIService;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${app.llm.provider:mock}")
    private String provider;

    @Value("${app.llm.api-key:}")
    private String apiKey;

    @Value("${app.llm.model:gpt-4o-mini}")
    private String model;

    @Value("${app.llm.endpoint:https://api.openai.com/v1/chat/completions}")
    private String endpoint;

    public LLMClientService(MockAIService mockAIService) {
        this.mockAIService = mockAIService;
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public AIAnalysisResult analyzeTicket(String title, String description) {
        // If mock mode is explicitly requested or no API key is supplied, use MockAIService
        if ("mock".equalsIgnoreCase(provider) || !StringUtils.hasText(apiKey)) {
            log.info("Using built-in intelligent Mock AI Service (No external LLM API key configured).");
            return mockAIService.analyzeTicket(title, description);
        }

        try {
            log.info("Sending ticket analysis request to external LLM provider: {}", provider);
            return callExternalLLM(title, description);
        } catch (Exception e) {
            log.error("External LLM API call failed: {}. Falling back gracefully to Mock AI Service.", e.getMessage());
            AIAnalysisResult fallbackResult = mockAIService.analyzeTicket(title, description);
            fallbackResult.setSummary("[Note: LLM API was unreachable; heuristic fallback used] " + fallbackResult.getSummary());
            return fallbackResult;
        }
    }

    private AIAnalysisResult callExternalLLM(String title, String description) throws Exception {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        String systemPrompt = "You are an expert customer support ticket intelligence AI. " +
                "Analyze the customer ticket and return ONLY a valid JSON object (no markdown formatting, no code blocks) with the following structure:\n" +
                "{\n" +
                "  \"category\": \"TECHNICAL | BILLING | GENERAL | ACCOUNT | FEATURE_REQUEST\",\n" +
                "  \"priority\": \"LOW | MEDIUM | HIGH | URGENT\",\n" +
                "  \"sentiment\": \"POSITIVE | NEUTRAL | NEGATIVE\",\n" +
                "  \"summary\": \"Concise 1-2 sentence executive summary of the issue\",\n" +
                "  \"suggestedResponse\": \"Empathetic, professional, and actionable response for the human agent to review and optionally edit before sending.\"\n" +
                "}";

        String userPrompt = "Ticket Title: " + title + "\nTicket Description:\n" + description;

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", model);
        requestBody.put("temperature", 0.3);
        requestBody.put("messages", List.of(
                Map.of("role", "system", "content", systemPrompt),
                Map.of("role", "user", "content", userPrompt)
        ));

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
        ResponseEntity<String> response = restTemplate.exchange(endpoint, HttpMethod.POST, entity, String.class);

        if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            throw new RuntimeException("API returned non-200 status code: " + response.getStatusCode());
        }

        JsonNode rootNode = objectMapper.readTree(response.getBody());
        String content = rootNode.path("choices").get(0).path("message").path("content").asText();

        // Strip markdown backticks if model wrapped JSON in ```json ... ```
        content = content.replaceAll("^```json\\s*", "").replaceAll("^```\\s*", "").replaceAll("```$", "").trim();

        JsonNode jsonResponse = objectMapper.readTree(content);

        TicketCategory category = parseCategory(jsonResponse.path("category").asText());
        TicketPriority priority = parsePriority(jsonResponse.path("priority").asText());
        Sentiment sentiment = parseSentiment(jsonResponse.path("sentiment").asText());
        String summary = jsonResponse.path("summary").asText("Automated issue summary unavailable.");
        String suggestedResponse = jsonResponse.path("suggestedResponse").asText("Thank you for contacting support.");

        return new AIAnalysisResult(category, priority, sentiment, summary, suggestedResponse, false);
    }

    private TicketCategory parseCategory(String val) {
        try {
            return TicketCategory.valueOf(val.toUpperCase().trim());
        } catch (Exception e) {
            return TicketCategory.GENERAL;
        }
    }

    private TicketPriority parsePriority(String val) {
        try {
            return TicketPriority.valueOf(val.toUpperCase().trim());
        } catch (Exception e) {
            return TicketPriority.MEDIUM;
        }
    }

    private Sentiment parseSentiment(String val) {
        try {
            return Sentiment.valueOf(val.toUpperCase().trim());
        } catch (Exception e) {
            return Sentiment.NEUTRAL;
        }
    }
}
