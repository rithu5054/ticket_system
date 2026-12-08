package com.ticketsystem.ai;

/**
 * Common contract for AI intelligence services.
 * Both real LLM client and mock fallback implement this interface.
 */
public interface AIService {

    /**
     * Analyzes ticket title and description to produce category, priority,
     * sentiment, executive summary, and human-in-the-loop suggested response.
     */
    AIAnalysisResult analyzeTicket(String title, String description);
}
