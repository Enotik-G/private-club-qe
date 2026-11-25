package org.example.privateclubqe.repository;

import org.example.privateclubqe.model.Participants;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParticipantsRepository extends JpaRepository<Long, Participants> {
}
