package com.ticketsystem.service;

import com.ticketsystem.ai.AIAnalysisResult;
import com.ticketsystem.ai.AIService;
import com.ticketsystem.dto.ai.AIAnalysisResponseDto;
import com.ticketsystem.entity.AIAnalysis;
import com.ticketsystem.entity.Ticket;
import com.ticketsystem.exception.ResourceNotFoundException;
import com.ticketsystem.repository.AIAnalysisRepository;
import com.ticketsystem.repository.TicketRepository;
import com.ticketsystem.security.UserPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service managing ticket intelligence analysis, AI model communication,
 * and persistence of intelligence reports.
 */
@Service
public class AIAnalysisService {

    private final AIAnalysisRepository aiAnalysisRepository;
    private final TicketRepository ticketRepository;
    private final AIService aiService;

    public AIAnalysisService(AIAnalysisRepository aiAnalysisRepository,
                             TicketRepository ticketRepository,
                             AIService aiService) {
        this.aiAnalysisRepository = aiAnalysisRepository;
        this.ticketRepository = ticketRepository;
        this.aiService = aiService;
    }

    /**
     * Executes AI analysis on the ticket's title and description.
     * Generates category, priority, sentiment, summary, and a suggested response.
     *
     * IMPORTANT: The suggested response is stored for human agent review;
     * it is NEVER sent to the customer automatically.
     */
    @Transactional
    public AIAnalysisResponseDto analyzeTicket(Long ticketId, UserPrincipal currentUser) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", "id", ticketId));

        // Call AI Service (either external LLM or intelligent fallback)
        AIAnalysisResult result = aiService.analyzeTicket(ticket.getTitle(), ticket.getDescription());

        // Update existing analysis or persist new record
        AIAnalysis analysis = aiAnalysisRepository.findByTicketId(ticketId)
                .orElse(new AIAnalysis());

        analysis.setCategory(result.getCategory());
        analysis.setPriority(result.getPriority());
        analysis.setSentiment(result.getSentiment());
        analysis.setSummary(result.getSummary());
        analysis.setSuggestedResponse(result.getSuggestedResponse());
        analysis.setTicket(ticket);

        AIAnalysis saved = aiAnalysisRepository.save(analysis);

        return AIAnalysisResponseDto.fromEntity(saved, result.isMock());
    }

    /**
     * Retrieves the existing AI analysis for a ticket.
     */
    @Transactional(readOnly = true)
    public AIAnalysisResponseDto getTicketAnalysis(Long ticketId, UserPrincipal currentUser) {
        // Ensure ticket exists
        if (!ticketRepository.existsById(ticketId)) {
            throw new ResourceNotFoundException("Ticket", "id", ticketId);
        }

        AIAnalysis analysis = aiAnalysisRepository.findByTicketId(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("AI analysis not yet generated for ticket ID: " + ticketId));

        return AIAnalysisResponseDto.fromEntity(analysis, false);
    }
}
