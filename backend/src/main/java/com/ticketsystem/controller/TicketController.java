package com.ticketsystem.controller;

import com.ticketsystem.dto.common.ApiResponse;
import com.ticketsystem.dto.common.PageResponse;
import com.ticketsystem.dto.ticket.CreateTicketRequest;
import com.ticketsystem.dto.ticket.TicketResponseDto;
import com.ticketsystem.dto.ticket.UpdateTicketRequest;
import com.ticketsystem.entity.Role;
import com.ticketsystem.entity.TicketCategory;
import com.ticketsystem.entity.TicketPriority;
import com.ticketsystem.entity.TicketStatus;
import com.ticketsystem.security.UserPrincipal;
import com.ticketsystem.service.TicketService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controller handling support ticket operations (CRUD, search, filtering, pagination).
 */
@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    /**
     * POST /api/tickets
     * Creates a new ticket (primarily used by Customers).
     */
    @PostMapping
    public ResponseEntity<ApiResponse<TicketResponseDto>> createTicket(
            @Valid @RequestBody CreateTicketRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        TicketResponseDto created = ticketService.createTicket(request, currentUser);
        return new ResponseEntity<>(
                ApiResponse.success("Ticket created successfully", created),
                HttpStatus.CREATED
        );
    }

    /**
     * GET /api/tickets
     * Retrieves tickets based on role:
     * - CUSTOMER: returns only the customer's own tickets.
     * - AGENT/ADMIN: returns all tickets with optional search, filtering, and pagination.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<TicketResponseDto>>> getTickets(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) TicketStatus status,
            @RequestParam(required = false) TicketPriority priority,
            @RequestParam(required = false) TicketCategory category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction,
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        Sort.Direction sortDir = "asc".equalsIgnoreCase(direction) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDir, sortBy));

        PageResponse<TicketResponseDto> response;
        if (currentUser.getRole() == Role.ROLE_CUSTOMER) {
            response = ticketService.getCustomerTickets(currentUser, pageable);
        } else {
            response = ticketService.getAgentTickets(search, status, priority, category, pageable);
        }

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * GET /api/tickets/recent
     * Retrieves recent tickets for customer dashboard.
     */
    @GetMapping("/recent")
    public ResponseEntity<ApiResponse<List<TicketResponseDto>>> getRecentTickets(
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        List<TicketResponseDto> recent = ticketService.getRecentCustomerTickets(currentUser);
        return ResponseEntity.ok(ApiResponse.success(recent));
    }

    /**
     * GET /api/tickets/stats/customer
     * Retrieves summary stats for customer dashboard.
     */
    @GetMapping("/stats/customer")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCustomerStats(
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        Map<String, Object> stats = ticketService.getCustomerStats(currentUser);
        return ResponseEntity.ok(ApiResponse.success(stats));
    }

    /**
     * GET /api/tickets/stats/agent
     * Retrieves summary stats for agent dashboard.
     */
    @GetMapping("/stats/agent")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAgentStats() {
        Map<String, Object> stats = ticketService.getAgentStats();
        return ResponseEntity.ok(ApiResponse.success(stats));
    }

    /**
     * GET /api/tickets/{id}
     * Retrieves a single ticket by its ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TicketResponseDto>> getTicketById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        TicketResponseDto ticket = ticketService.getTicketById(id, currentUser);
        return ResponseEntity.ok(ApiResponse.success(ticket));
    }

    /**
     * PUT /api/tickets/{id}
     * Updates ticket status, priority, category, or assigned agent.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TicketResponseDto>> updateTicket(
            @PathVariable Long id,
            @RequestBody UpdateTicketRequest request,
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        TicketResponseDto updated = ticketService.updateTicket(id, request, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Ticket updated successfully", updated));
    }

    /**
     * DELETE /api/tickets/{id}
     * Deletes a ticket by ID.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTicket(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        ticketService.deleteTicket(id, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Ticket deleted successfully", null));
    }
}
