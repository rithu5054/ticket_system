package com.ticketsystem.repository;

import com.ticketsystem.entity.AIAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data JPA Repository for AIAnalysis entity.
 */
@Repository
public interface AIAnalysisRepository extends JpaRepository<AIAnalysis, Long> {

    Optional<AIAnalysis> findByTicketId(Long ticketId);

    boolean existsByTicketId(Long ticketId);

    void deleteByTicketId(Long ticketId);
}
