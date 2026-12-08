package com.ticketsystem.repository;

import com.ticketsystem.entity.Ticket;
import com.ticketsystem.entity.TicketCategory;
import com.ticketsystem.entity.TicketPriority;
import com.ticketsystem.entity.TicketStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA Repository for Ticket entity.
 * Handles ticket queries, customer-specific pagination, and agent search/filtering.
 */
@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    // Customer tickets with pagination
    Page<Ticket> findByCustomerId(Long customerId, Pageable pageable);

    List<Ticket> findTop5ByCustomerIdOrderByCreatedAtDesc(Long customerId);

    // Agent tickets with dynamic search and filtering
    @Query("SELECT t FROM Ticket t " +
           "WHERE (:search IS NULL OR LOWER(t.title) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "       OR LOWER(t.description) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "AND (:status IS NULL OR t.status = :status) " +
           "AND (:priority IS NULL OR t.priority = :priority) " +
           "AND (:category IS NULL OR t.category = :category)")
    Page<Ticket> findWithFilters(
            @Param("search") String search,
            @Param("status") TicketStatus status,
            @Param("priority") TicketPriority priority,
            @Param("category") TicketCategory category,
            Pageable pageable
    );

    // Dashboard metrics
    long countByStatus(TicketStatus status);

    long countByPriority(TicketPriority priority);

    long countByCustomerId(Long customerId);

    long countByCustomerIdAndStatus(Long customerId, TicketStatus status);

    List<Ticket> findTop5ByOrderByCreatedAtDesc();
}
