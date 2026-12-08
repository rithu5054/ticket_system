package com.ticketsystem.ai;

import com.ticketsystem.entity.Sentiment;
import com.ticketsystem.entity.TicketCategory;
import com.ticketsystem.entity.TicketPriority;

/**
 * Result data holder produced by the AI analysis engine.
 */
public class AIAnalysisResult {

    private TicketCategory category;
    private TicketPriority priority;
    private Sentiment sentiment;
    private String summary;
    private String suggestedResponse;
    private boolean isMock;

    public AIAnalysisResult() {
    }

    public AIAnalysisResult(TicketCategory category, TicketPriority priority, Sentiment sentiment,
                            String summary, String suggestedResponse, boolean isMock) {
        this.category = category;
        this.priority = priority;
        this.sentiment = sentiment;
        this.summary = summary;
        this.suggestedResponse = suggestedResponse;
        this.isMock = isMock;
    }

    public TicketCategory getCategory() {
        return category;
    }

    public void setCategory(TicketCategory category) {
        this.category = category;
    }

    public TicketPriority getPriority() {
        return priority;
    }

    public void setPriority(TicketPriority priority) {
        this.priority = priority;
    }

    public Sentiment getSentiment() {
        return sentiment;
    }

    public void setSentiment(Sentiment sentiment) {
        this.sentiment = sentiment;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getSuggestedResponse() {
        return suggestedResponse;
    }

    public void setSuggestedResponse(String suggestedResponse) {
        this.suggestedResponse = suggestedResponse;
    }

    public boolean isMock() {
        return isMock;
    }

    public void setMock(boolean mock) {
        isMock = mock;
    }
}
