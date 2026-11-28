package org.example.privateclubqe.service;

import lombok.RequiredArgsConstructor;
import org.example.privateclubqe.dto.TicketRequest;
import org.example.privateclubqe.dto.TicketResponse;
import org.example.privateclubqe.model.Participant;
import org.example.privateclubqe.model.Tickets;
import org.example.privateclubqe.repository.ParticipantsRepository;
import org.example.privateclubqe.repository.TicketsRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketsRepository ticketsRepository;
    private final ParticipantsRepository participantsRepository;

    public TicketResponse create(TicketRequest request) {
        Participant participant = participantsRepository
                .findById(request.participantId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Участник не найден"));

        Tickets saved = ticketsRepository.save(new Tickets(participant));

        return toResponse(saved);
    }

    private TicketResponse toResponse(Tickets ticket) {
        return new TicketResponse(ticket.getId(), ticket.getParticipants().getId(), ticket.getUsedAt());
    }
}
