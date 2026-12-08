package com.ticketsystem.service;

import com.ticketsystem.dto.message.CreateMessageRequest;
import com.ticketsystem.dto.message.MessageResponseDto;
import com.ticketsystem.entity.Role;
import com.ticketsystem.entity.Ticket;
import com.ticketsystem.entity.TicketMessage;
import com.ticketsystem.entity.TicketStatus;
import com.ticketsystem.entity.User;
import com.ticketsystem.exception.ResourceNotFoundException;
import com.ticketsystem.exception.UnauthorizedException;
import com.ticketsystem.repository.TicketMessageRepository;
import com.ticketsystem.repository.TicketRepository;
import com.ticketsystem.repository.UserRepository;
import com.ticketsystem.security.UserPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service managing conversation messages between customers and support agents.
 */
@Service
public class TicketMessageService {

    private final TicketMessageRepository messageRepository;
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;

    public TicketMessageService(TicketMessageRepository messageRepository,
                                TicketRepository ticketRepository,
                                UserRepository userRepository) {
        this.messageRepository = messageRepository;
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
    }

    /**
     * Adds a message to a ticket conversation thread.
     * Enforces access control and updates ticket status when an agent responds.
     */
    @Transactional
    public MessageResponseDto addMessage(Long ticketId, CreateMessageRequest request, UserPrincipal currentUser) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", "id", ticketId));

        // Customers can only add messages to their own tickets
        if (currentUser.getRole() == Role.ROLE_CUSTOMER &&
                !ticket.getCustomer().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("You cannot post a message to another customer's ticket.");
        }

        User sender = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", currentUser.getId()));

        TicketMessage message = new TicketMessage(request.getMessage().trim(), ticket, sender);
        TicketMessage saved = messageRepository.save(message);

        // If an Agent replies to an OPEN ticket, move status to IN_PROGRESS
        if (currentUser.getRole() == Role.ROLE_AGENT || currentUser.getRole() == Role.ROLE_ADMIN) {
            if (ticket.getStatus() == TicketStatus.OPEN) {
                ticket.setStatus(TicketStatus.IN_PROGRESS);
            }
            if (ticket.getAssignedAgent() == null) {
                ticket.setAssignedAgent(sender);
            }
            ticketRepository.save(ticket);
        }

        return MessageResponseDto.fromEntity(saved);
    }

    /**
     * Retrieves all messages for a ticket conversation thread in chronological order.
     */
    @Transactional(readOnly = true)
    public List<MessageResponseDto> getMessagesForTicket(Long ticketId, UserPrincipal currentUser) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket", "id", ticketId));

        if (currentUser.getRole() == Role.ROLE_CUSTOMER &&
                !ticket.getCustomer().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("You cannot view messages from another customer's ticket.");
        }

        return messageRepository.findByTicketIdOrderByCreatedAtAsc(ticketId).stream()
                .map(MessageResponseDto::fromEntity)
                .toList();
    }
}
