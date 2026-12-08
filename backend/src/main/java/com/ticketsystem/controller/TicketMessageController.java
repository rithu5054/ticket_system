package com.ticketsystem.controller;

import com.ticketsystem.dto.common.ApiResponse;
import com.ticketsystem.dto.message.CreateMessageRequest;
import com.ticketsystem.dto.message.MessageResponseDto;
import com.ticketsystem.security.UserPrincipal;
import com.ticketsystem.service.TicketMessageService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller handling messages and replies inside a ticket conversation thread.
 */
@RestController
@RequestMapping("/api/tickets/{ticketId}/messages")
public class TicketMessageController {

    private final TicketMessageService messageService;

    public TicketMessageController(TicketMessageService messageService) {
        this.messageService = messageService;
    }

    /**
     * POST /api/tickets/{ticketId}/messages
     * Sends a reply to the ticket thread.
     */
    @PostMapping
    public ResponseEntity<ApiResponse<MessageResponseDto>> addMessage(
            @PathVariable Long ticketId,
            @Valid @RequestBody CreateMessageRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        MessageResponseDto message = messageService.addMessage(ticketId, request, currentUser);
        return new ResponseEntity<>(
                ApiResponse.success("Message sent successfully", message),
                HttpStatus.CREATED
        );
    }

    /**
     * GET /api/tickets/{ticketId}/messages
     * Retrieves all messages belonging to this ticket thread.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<MessageResponseDto>>> getMessages(
            @PathVariable Long ticketId,
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        List<MessageResponseDto> messages = messageService.getMessagesForTicket(ticketId, currentUser);
        return ResponseEntity.ok(ApiResponse.success(messages));
    }
}
