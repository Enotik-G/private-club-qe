package org.example.privateclubqe.repository;

import jakarta.persistence.LockModeType;
import org.example.privateclubqe.model.Tickets;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TicketsRepository extends JpaRepository<Tickets, Long> {
    List<Tickets> findAllByParticipants_Id(Long participantId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Tickets> findByQrToken(UUID qrToken);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Tickets> findTicketById(Long id);

}
