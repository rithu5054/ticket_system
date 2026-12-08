package com.ticketsystem.dto.ticket;

import com.ticketsystem.entity.TicketCategory;
import com.ticketsystem.entity.TicketPriority;
import com.ticketsystem.entity.TicketStatus;

/**
 * Payload for support agent / admin updating ticket metadata.
 */
public class UpdateTicketRequest {

    private TicketStatus status;
    private TicketCategory category;
    private TicketPriority priority;
    private Long assignedAgentId;

    public UpdateTicketRequest() {
    }

    public UpdateTicketRequest(TicketStatus status, TicketCategory category, TicketPriority priority, Long assignedAgentId) {
        this.status = status;
        this.category = category;
        this.priority = priority;
        this.assignedAgentId = assignedAgentId;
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

    public Long getAssignedAgentId() {
        return assignedAgentId;
    }

    public void setAssignedAgentId(Long assignedAgentId) {
        this.assignedAgentId = assignedAgentId;
    }
}
