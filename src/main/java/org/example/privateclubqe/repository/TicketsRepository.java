package org.example.privateclubqe.repository;

import org.example.privateclubqe.model.Tickets;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TicketsRepository extends JpaRepository<Tickets, UUID> {
    List<Tickets> findAllByParticipants_Id(Long participantId);

}
