package org.example.privateclubqe.repository;

import jakarta.persistence.LockModeType;
import org.example.privateclubqe.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TicketsRepository extends JpaRepository<Ticket, Long> {
    List<Ticket> findAllByParticipant_Id(Long participantId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Ticket> findByQrToken(UUID qrToken);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Ticket> findTicketById(Long id);

}
