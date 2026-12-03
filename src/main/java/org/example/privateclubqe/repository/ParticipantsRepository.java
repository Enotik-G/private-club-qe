package org.example.privateclubqe.repository;

import org.example.privateclubqe.model.Participant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParticipantsRepository extends JpaRepository<Participant, Long> {
}
