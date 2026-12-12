package org.example.privateclubqe.dto;

import java.util.List;

public record ParticipantResponse(Long id, String name, String surname, String fatherland,
                                  List<TicketResponse> tickets) {
}
