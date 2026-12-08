package com.ticketsystem.dto.ticket;

import com.ticketsystem.dto.auth.UserSummaryDto;
import com.ticketsystem.entity.Ticket;
import com.ticketsystem.entity.TicketCategory;
import com.ticketsystem.entity.TicketPriority;
import com.ticketsystem.entity.TicketStatus;

import java.time.LocalDateTime;

/**
 * Clean data transfer object for returning ticket details to frontend.
 * Protects database entity internals from direct exposure.
 */
public class TicketResponseDto {

    private Long id;
    private String title;
    private String description;
    private TicketStatus status;
    private TicketCategory category;
    private TicketPriority priority;
    private UserSummaryDto customer;
    private UserSummaryDto assignedAgent;
    private boolean hasAiAnalysis;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public TicketResponseDto() {
    }

    public static TicketResponseDto fromEntity(Ticket ticket, boolean hasAiAnalysis) {
        if (ticket == null) return null;

        TicketResponseDto dto = new TicketResponseDto();
        dto.setId(ticket.getId());
        dto.setTitle(ticket.getTitle());
        dto.setDescription(ticket.getDescription());
        dto.setStatus(ticket.getStatus());
        dto.setCategory(ticket.getCategory());
        dto.setPriority(ticket.getPriority());
        dto.setCustomer(UserSummaryDto.fromEntity(ticket.getCustomer()));
        dto.setAssignedAgent(UserSummaryDto.fromEntity(ticket.getAssignedAgent()));
        dto.setHasAiAnalysis(hasAiAnalysis);
        dto.setCreatedAt(ticket.getCreatedAt());
        dto.setUpdatedAt(ticket.getUpdatedAt());
        return dto;
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public void setStatus(TicketStatus status) {
        this.status = status;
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

    public UserSummaryDto getCustomer() {
        return customer;
    }

    public void setCustomer(UserSummaryDto customer) {
        this.customer = customer;
    }

    public UserSummaryDto getAssignedAgent() {
        return assignedAgent;
    }

    public void setAssignedAgent(UserSummaryDto assignedAgent) {
        this.assignedAgent = assignedAgent;
    }

    public boolean isHasAiAnalysis() {
        return hasAiAnalysis;
    }

    public void setHasAiAnalysis(boolean hasAiAnalysis) {
        this.hasAiAnalysis = hasAiAnalysis;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
