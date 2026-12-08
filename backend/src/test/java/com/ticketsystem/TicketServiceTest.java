package com.ticketsystem;

import com.ticketsystem.dto.ticket.CreateTicketRequest;
import com.ticketsystem.dto.ticket.TicketResponseDto;
import com.ticketsystem.entity.*;
import com.ticketsystem.exception.UnauthorizedException;
import com.ticketsystem.repository.AIAnalysisRepository;
import com.ticketsystem.repository.TicketRepository;
import com.ticketsystem.repository.UserRepository;
import com.ticketsystem.security.UserPrincipal;
import com.ticketsystem.service.TicketService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TicketServiceTest {

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AIAnalysisRepository aiAnalysisRepository;

    @InjectMocks
    private TicketService ticketService;

    private User customer1;
    private User customer2;
    private User agentUser;
    private Ticket ticket1;

    @BeforeEach
    void setUp() {
        customer1 = new User("Customer One", "customer1@example.com", "pass", Role.ROLE_CUSTOMER);
        customer1.setId(101L);

        customer2 = new User("Customer Two", "customer2@example.com", "pass", Role.ROLE_CUSTOMER);
        customer2.setId(102L);

        agentUser = new User("Agent Sarah", "agent@example.com", "pass", Role.ROLE_AGENT);
        agentUser.setId(201L);

        ticket1 = new Ticket("Billing charge issue", "I was charged twice.", TicketCategory.BILLING, TicketPriority.HIGH, customer1);
        ticket1.setId(1L);
    }

    @Test
    @DisplayName("Customer can view their own ticket")
    void shouldAllowCustomerToViewOwnTicket() {
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket1));
        when(aiAnalysisRepository.existsByTicketId(1L)).thenReturn(false);

        UserPrincipal customerPrincipal = new UserPrincipal(
                101L, "Customer One", "customer1@example.com", "pass", Role.ROLE_CUSTOMER,
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_CUSTOMER"))
        );

        TicketResponseDto dto = ticketService.getTicketById(1L, customerPrincipal);

        assertNotNull(dto);
        assertEquals("Billing charge issue", dto.getTitle());
        assertEquals(TicketCategory.BILLING, dto.getCategory());
    }

    @Test
    @DisplayName("Customer cannot view another customer's ticket (UnauthorizedException)")
    void shouldRejectCustomerViewingOtherCustomerTicket() {
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket1));

        // Different customer (ID: 102)
        UserPrincipal otherCustomerPrincipal = new UserPrincipal(
                102L, "Customer Two", "customer2@example.com", "pass", Role.ROLE_CUSTOMER,
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_CUSTOMER"))
        );

        assertThrows(UnauthorizedException.class, () -> ticketService.getTicketById(1L, otherCustomerPrincipal));
    }

    @Test
    @DisplayName("Agent can view any customer's ticket")
    void shouldAllowAgentToViewAnyCustomerTicket() {
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket1));
        when(aiAnalysisRepository.existsByTicketId(1L)).thenReturn(false);

        UserPrincipal agentPrincipal = new UserPrincipal(
                201L, "Agent Sarah", "agent@example.com", "pass", Role.ROLE_AGENT,
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_AGENT"))
        );

        TicketResponseDto dto = ticketService.getTicketById(1L, agentPrincipal);

        assertNotNull(dto);
        assertEquals("Billing charge issue", dto.getTitle());
    }
}
