package com.ticketsystem.service;

import com.ticketsystem.dto.admin.AdminStatsDto;
import com.ticketsystem.dto.admin.UserManagementDto;
import com.ticketsystem.entity.Role;
import com.ticketsystem.entity.TicketPriority;
import com.ticketsystem.entity.TicketStatus;
import com.ticketsystem.entity.User;
import com.ticketsystem.exception.BadRequestException;
import com.ticketsystem.exception.ResourceNotFoundException;
import com.ticketsystem.repository.TicketRepository;
import com.ticketsystem.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service managing administrative features including user role administration
 * and aggregate system analytics.
 */
@Service
public class AdminService {

    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;

    public AdminService(UserRepository userRepository, TicketRepository ticketRepository) {
        this.userRepository = userRepository;
        this.ticketRepository = ticketRepository;
    }

    /**
     * Retrieves all registered users for admin management.
     */
    @Transactional(readOnly = true)
    public List<UserManagementDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(UserManagementDto::fromEntity)
                .toList();
    }

    /**
     * Updates a user's role (Customer, Agent, or Admin).
     */
    @Transactional
    public UserManagementDto updateUserRole(Long userId, Role newRole) {
        if (newRole == null) {
            throw new BadRequestException("Role cannot be null");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        user.setRole(newRole);
        User saved = userRepository.save(user);

        return UserManagementDto.fromEntity(saved);
    }

    /**
     * Calculates aggregate system metrics for the Admin dashboard.
     */
    @Transactional(readOnly = true)
    public AdminStatsDto getSystemStatistics() {
        AdminStatsDto stats = new AdminStatsDto();

        // User metrics
        stats.setTotalUsers(userRepository.count());
        stats.setTotalCustomers(userRepository.countByRole(Role.ROLE_CUSTOMER));
        stats.setTotalAgents(userRepository.countByRole(Role.ROLE_AGENT));
        stats.setTotalAdmins(userRepository.countByRole(Role.ROLE_ADMIN));

        // Ticket metrics
        stats.setTotalTickets(ticketRepository.count());
        stats.setOpenTickets(ticketRepository.countByStatus(TicketStatus.OPEN));
        stats.setInProgressTickets(ticketRepository.countByStatus(TicketStatus.IN_PROGRESS));
        stats.setResolvedTickets(ticketRepository.countByStatus(TicketStatus.RESOLVED));
        stats.setClosedTickets(ticketRepository.countByStatus(TicketStatus.CLOSED));
        stats.setUrgentTickets(ticketRepository.countByPriority(TicketPriority.URGENT));

        return stats;
    }
}
