package com.ticketsystem.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Stores the AI-generated intelligence report for a support ticket.
 * Includes category suggestion, priority assessment, sentiment analysis,
 * executive summary, and a suggested agent response.
 *
 * NOTE: The suggested response is NEVER automatically sent to the customer;
 * it must be reviewed and sent by a human support agent.
 */
@Entity
@Table(name = "ai_analyses")
public class AIAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private TicketCategory category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TicketPriority priority;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Sentiment sentiment;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String summary;

    @Column(name = "suggested_response", nullable = false, columnDefinition = "TEXT")
    private String suggestedResponse;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id", nullable = false, unique = true)
    private Ticket ticket;

    public AIAnalysis() {
    }

    public AIAnalysis(TicketCategory category, TicketPriority priority, Sentiment sentiment,
                      String summary, String suggestedResponse, Ticket ticket) {
        this.category = category;
        this.priority = priority;
        this.sentiment = sentiment;
        this.summary = summary;
        this.suggestedResponse = suggestedResponse;
        this.ticket = ticket;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Ticket getTicket() {
        return ticket;
    }

    public void setTicket(Ticket ticket) {
        this.ticket = ticket;
    }
}
