package com.ticketsystem.dto.ai;

import com.ticketsystem.entity.AIAnalysis;
import com.ticketsystem.entity.Sentiment;
import com.ticketsystem.entity.TicketCategory;
import com.ticketsystem.entity.TicketPriority;

import java.time.LocalDateTime;

/**
 * Clean data transfer object for AI intelligence analysis.
 */
public class AIAnalysisResponseDto {

    private Long id;
    private Long ticketId;
    private TicketCategory category;
    private TicketPriority priority;
    private Sentiment sentiment;
    private String summary;
    private String suggestedResponse;
    private LocalDateTime createdAt;
    private boolean isMock;
    private String disclaimer = "AI suggested responses must be reviewed and verified by a support agent before sending.";

    public AIAnalysisResponseDto() {
    }

    public static AIAnalysisResponseDto fromEntity(AIAnalysis analysis, boolean isMock) {
        if (analysis == null) return null;

        AIAnalysisResponseDto dto = new AIAnalysisResponseDto();
        dto.setId(analysis.getId());
        dto.setTicketId(analysis.getTicket().getId());
        dto.setCategory(analysis.getCategory());
        dto.setPriority(analysis.getPriority());
        dto.setSentiment(analysis.getSentiment());
        dto.setSummary(analysis.getSummary());
        dto.setSuggestedResponse(analysis.getSuggestedResponse());
        dto.setCreatedAt(analysis.getCreatedAt());
        dto.setMock(isMock);
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTicketId() {
        return ticketId;
    }

    public void setTicketId(Long ticketId) {
        this.ticketId = ticketId;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isMock() {
        return isMock;
    }

    public void setMock(boolean mock) {
        isMock = mock;
    }

    public String getDisclaimer() {
        return disclaimer;
    }

    public void setDisclaimer(String disclaimer) {
        this.disclaimer = disclaimer;
    }
}
