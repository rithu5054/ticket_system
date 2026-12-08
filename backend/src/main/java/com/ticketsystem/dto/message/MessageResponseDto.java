package com.ticketsystem.dto.message;

import com.ticketsystem.dto.auth.UserSummaryDto;
import com.ticketsystem.entity.TicketMessage;

import java.time.LocalDateTime;

/**
 * Clean data transfer object for returning conversation messages.
 */
public class MessageResponseDto {

    private Long id;
    private String message;
    private Long ticketId;
    private UserSummaryDto sender;
    private LocalDateTime createdAt;

    public MessageResponseDto() {
    }

    public static MessageResponseDto fromEntity(TicketMessage message) {
        if (message == null) return null;

        MessageResponseDto dto = new MessageResponseDto();
        dto.setId(message.getId());
        dto.setMessage(message.getMessage());
        dto.setTicketId(message.getTicket().getId());
        dto.setSender(UserSummaryDto.fromEntity(message.getSender()));
        dto.setCreatedAt(message.getCreatedAt());
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Long getTicketId() {
        return ticketId;
    }

    public void setTicketId(Long ticketId) {
        this.ticketId = ticketId;
    }

    public UserSummaryDto getSender() {
        return sender;
    }

    public void setSender(UserSummaryDto sender) {
        this.sender = sender;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
