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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketsRepository ticketsRepository;
    private final ParticipantsRepository participantsRepository;

    public TicketResponse create(TicketRequest request) {
        Participant participant = participantsRepository.findById(request.participantId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Участник не найден"));

        Tickets saved = ticketsRepository.save(new Tickets(participant));

        return toResponse(saved);
    }

    public List<TicketResponse> getTicketsByIdParticipant(Long id) {
        return ticketsRepository.findAllByParticipants_Id(id).stream().map(this::toResponse).toList();
    }

    public List<TicketResponse> getAllTickets() {
        return ticketsRepository.findAll().stream().map(this::toResponse).toList();
    }

    public void remove(Long id) {
        ticketsRepository.deleteById(id);
    }

    @Transactional
    public TicketResponse update(Long id) {
        Tickets ticket = ticketsRepository.findTicketById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Билет не найден"));

        ticket.setQrToken(UUID.randomUUID());

        return toResponse(ticket);
    }

    private TicketResponse toResponse(Tickets ticket) {
        return new TicketResponse(ticket.getId(), ticket.getParticipants().getId(), ticket.getQrToken());
    }
}
