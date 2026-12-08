package com.ticketsystem.controller;

import com.ticketsystem.dto.ai.AIAnalysisResponseDto;
import com.ticketsystem.dto.common.ApiResponse;
import com.ticketsystem.security.UserPrincipal;
import com.ticketsystem.service.AIAnalysisService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * Controller handling AI ticket intelligence and analysis generation.
 * Restricted to Support Agents and Administrators.
 */
@RestController
@RequestMapping("/api/tickets/{ticketId}")
public class AIController {

    private final AIAnalysisService aiAnalysisService;

    public AIController(AIAnalysisService aiAnalysisService) {
        this.aiAnalysisService = aiAnalysisService;
    }

    /**
     * POST /api/tickets/{ticketId}/analyze
     * Triggers AI intelligence analysis on the ticket.
     * Generates category, priority, sentiment, summary, and suggested response.
     */
    @PostMapping("/analyze")
    @PreAuthorize("hasAnyRole('AGENT', 'ADMIN')")
    public ResponseEntity<ApiResponse<AIAnalysisResponseDto>> analyzeTicket(
            @PathVariable Long ticketId,
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        AIAnalysisResponseDto analysis = aiAnalysisService.analyzeTicket(ticketId, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Ticket analyzed successfully", analysis));
    }

    /**
     * GET /api/tickets/{ticketId}/analysis
     * Retrieves the existing AI intelligence report for a ticket.
     */
    @GetMapping("/analysis")
    @PreAuthorize("hasAnyRole('AGENT', 'ADMIN')")
    public ResponseEntity<ApiResponse<AIAnalysisResponseDto>> getTicketAnalysis(
            @PathVariable Long ticketId,
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {
        AIAnalysisResponseDto analysis = aiAnalysisService.getTicketAnalysis(ticketId, currentUser);
        return ResponseEntity.ok(ApiResponse.success(analysis));
    }
}
