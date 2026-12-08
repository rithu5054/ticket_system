package com.ticketsystem.service;

import com.ticketsystem.dto.common.PageResponse;
import com.ticketsystem.dto.ticket.CreateTicketRequest;
import com.ticketsystem.dto.ticket.TicketResponseDto;
import com.ticketsystem.dto.ticket.UpdateTicketRequest;
import com.ticketsystem.entity.*;
import com.ticketsystem.exception.ResourceNotFoundException;
import com.ticketsystem.exception.UnauthorizedException;
import com.ticketsystem.repository.AIAnalysisRepository;
import com.ticketsystem.repository.TicketRepository;
import com.ticketsystem.repository.UserRepository;
import com.ticketsystem.security.UserPrincipal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service encapsulating core ticket management business logic,
 * role authorization, and database persistence.
 */
@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final AIAnalysisRepository aiAnalysisRepository;

    public TicketService(TicketRepository ticketRepository,
                         UserRepository userRepository,
                         AIAnalysisRepository aiAnalysisRepository) {
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
        this.aiAnalysisRepository = aiAnalysisRepository;
    }

    /**
     * Customer creates a new support ticket.
     */
    @Transactional
    public TicketResponseDto createTicket(CreateTicketRequest request, UserPrincipal currentUser) {
        User customer = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", currentUser.getId()));

        Ticket ticket = new Ticket(
                request.getTitle().trim(),
                request.getDescription().trim(),
                request.getCategory(),
                request.getPriority(),
                customer
        );

        Ticket saved = ticketRepository.save(ticket);
        return TicketResponseDto.fromEntity(saved, false);
    }

    /**
     * Retrieves a single ticket by ID.
     * Enforces authorization: Customers can ONLY access tickets they created.
     */
    @Transactional(readOnly = true)
    public TicketResponseDto getTicketById(Long id, UserPrincipal currentUser) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", "id", id));

        // Ownership enforcement for Customers
        if (currentUser.getRole() == Role.ROLE_CUSTOMER &&
                !ticket.getCustomer().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("You are not authorized to view another customer's ticket.");
        }

        boolean hasAi = aiAnalysisRepository.existsByTicketId(ticket.getId());
        return TicketResponseDto.fromEntity(ticket, hasAi);
    }

    /**
     * Retrieves paginated tickets for the logged-in Customer.
     */
    @Transactional(readOnly = true)
    public PageResponse<TicketResponseDto> getCustomerTickets(UserPrincipal currentUser, Pageable pageable) {
        Page<Ticket> page = ticketRepository.findByCustomerId(currentUser.getId(), pageable);
        List<TicketResponseDto> dtoList = page.getContent().stream()
                .map(t -> TicketResponseDto.fromEntity(t, aiAnalysisRepository.existsByTicketId(t.getId())))
                .toList();

        return PageResponse.of(page, dtoList);
    }

    /**
     * Retrieves recent tickets for customer dashboard overview.
     */
    @Transactional(readOnly = true)
    public List<TicketResponseDto> getRecentCustomerTickets(UserPrincipal currentUser) {
        return ticketRepository.findTop5ByCustomerIdOrderByCreatedAtDesc(currentUser.getId()).stream()
                .map(t -> TicketResponseDto.fromEntity(t, aiAnalysisRepository.existsByTicketId(t.getId())))
                .toList();
    }

    /**
     * Retrieves paginated tickets for Agents/Admins with search and filtering.
     */
    @Transactional(readOnly = true)
    public PageResponse<TicketResponseDto> getAgentTickets(
            String search,
            TicketStatus status,
            TicketPriority priority,
            TicketCategory category,
            Pageable pageable
    ) {
        String normalizedSearch = (search != null && !search.trim().isEmpty()) ? search.trim() : null;

        Page<Ticket> page = ticketRepository.findWithFilters(
                normalizedSearch, status, priority, category, pageable
        );

        List<TicketResponseDto> dtoList = page.getContent().stream()
                .map(t -> TicketResponseDto.fromEntity(t, aiAnalysisRepository.existsByTicketId(t.getId())))
                .toList();

        return PageResponse.of(page, dtoList);
    }

    /**
     * Updates ticket status, category, priority, or assigned agent.
     */
    @Transactional
    public TicketResponseDto updateTicket(Long id, UpdateTicketRequest request, UserPrincipal currentUser) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", "id", id));

        // Customers can only view, agents & admins can update
        if (currentUser.getRole() == Role.ROLE_CUSTOMER) {
            throw new UnauthorizedException("Customers cannot modify ticket metadata directly.");
        }

        if (request.getStatus() != null) {
            ticket.setStatus(request.getStatus());
        }
        if (request.getCategory() != null) {
            ticket.setCategory(request.getCategory());
        }
        if (request.getPriority() != null) {
            ticket.setPriority(request.getPriority());
        }
        if (request.getAssignedAgentId() != null) {
            User agent = userRepository.findById(request.getAssignedAgentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Agent", "id", request.getAssignedAgentId()));
            ticket.setAssignedAgent(agent);
        }

        Ticket saved = ticketRepository.save(ticket);
        boolean hasAi = aiAnalysisRepository.existsByTicketId(saved.getId());
        return TicketResponseDto.fromEntity(saved, hasAi);
    }

    /**
     * Deletes a ticket by ID (Admin or Customer creator).
     */
    @Transactional
    public void deleteTicket(Long id, UserPrincipal currentUser) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", "id", id));

        if (currentUser.getRole() == Role.ROLE_CUSTOMER &&
                !ticket.getCustomer().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("You cannot delete another customer's ticket.");
        }

        ticketRepository.delete(ticket);
    }

    /**
     * Returns statistics for customer dashboard.
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getCustomerStats(UserPrincipal currentUser) {
        Long customerId = currentUser.getId();
        long total = ticketRepository.countByCustomerId(customerId);
        long open = ticketRepository.countByCustomerIdAndStatus(customerId, TicketStatus.OPEN);
        long inProgress = ticketRepository.countByCustomerIdAndStatus(customerId, TicketStatus.IN_PROGRESS);
        long resolved = ticketRepository.countByCustomerIdAndStatus(customerId, TicketStatus.RESOLVED);

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalTickets", total);
        stats.put("openTickets", open);
        stats.put("inProgressTickets", inProgress);
        stats.put("resolvedTickets", resolved);
        return stats;
    }

    /**
     * Returns statistics for agent dashboard.
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getAgentStats() {
        long open = ticketRepository.countByStatus(TicketStatus.OPEN);
        long inProgress = ticketRepository.countByStatus(TicketStatus.IN_PROGRESS);
        long resolved = ticketRepository.countByStatus(TicketStatus.RESOLVED);
        long highPriority = ticketRepository.countByPriority(TicketPriority.HIGH);
        long urgent = ticketRepository.countByPriority(TicketPriority.URGENT);

        Map<String, Object> stats = new HashMap<>();
        stats.put("openTickets", open);
        stats.put("inProgressTickets", inProgress);
        stats.put("resolvedTickets", resolved);
        stats.put("highPriorityTickets", highPriority + urgent);
        return stats;
    }
}
