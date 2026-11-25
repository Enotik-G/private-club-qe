package org.example.privateclubqe.dto;

import org.example.privateclubqe.model.Tickets;

import java.util.List;

public record ParticipantResponse(Long id, String name, String surname, String fatherland, List<Tickets> tickets) {
}
