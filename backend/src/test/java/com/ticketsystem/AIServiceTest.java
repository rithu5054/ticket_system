package com.ticketsystem;

import com.ticketsystem.ai.AIAnalysisResult;
import com.ticketsystem.ai.LLMClientService;
import com.ticketsystem.ai.MockAIService;
import com.ticketsystem.entity.Sentiment;
import com.ticketsystem.entity.TicketCategory;
import com.ticketsystem.entity.TicketPriority;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class AIServiceTest {

    private final MockAIService mockAIService = new MockAIService();

    @Test
    @DisplayName("Mock AI correctly detects billing issue and negative sentiment")
    void shouldDetectBillingAndNegativeSentiment() {
        AIAnalysisResult result = mockAIService.analyzeTicket(
                "Charged twice on credit card",
                "I was billed twice for my subscription. Please refund immediately!"
        );

        assertEquals(TicketCategory.BILLING, result.getCategory());
        assertEquals(Sentiment.NEGATIVE, result.getSentiment());
        assertTrue(result.getPriority() == TicketPriority.HIGH || result.getPriority() == TicketPriority.URGENT);
        assertNotNull(result.getSuggestedResponse());
        assertTrue(result.getSuggestedResponse().contains("refund") || result.getSuggestedResponse().contains("transaction"));
        assertTrue(result.isMock());
    }

    @Test
    @DisplayName("Mock AI correctly detects technical error and urgent priority")
    void shouldDetectTechnicalAndUrgent() {
        AIAnalysisResult result = mockAIService.analyzeTicket(
                "Server 500 error on checkout page",
                "System crash! The entire checkout is broken and throwing 500 exception. Urgent!"
        );

        assertEquals(TicketCategory.TECHNICAL, result.getCategory());
        assertEquals(TicketPriority.URGENT, result.getPriority());
        assertNotNull(result.getSummary());
        assertTrue(result.getSummary().contains("Technical issue"));
    }

    @Test
    @DisplayName("LLMClientService gracefully delegates to Mock when API key is not provided")
    void shouldFallbackGracefullyWhenApiKeyMissing() {
        LLMClientService llmClient = new LLMClientService(mockAIService);
        // Default provider is 'mock' and no API key is provided
        AIAnalysisResult result = llmClient.analyzeTicket(
                "How do I update my profile name?",
                "Could someone please tell me where the settings page is?"
        );

        assertNotNull(result);
        assertEquals(TicketCategory.GENERAL, result.getCategory());
        assertTrue(result.isMock());
    }
}
