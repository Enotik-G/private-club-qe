package org.example.privateclubqe.service;

import lombok.RequiredArgsConstructor;
import org.example.privateclubqe.dto.TicketRequest;
import org.example.privateclubqe.dto.TicketResponse;
import org.example.privateclubqe.exeption.TicketNotFoundException;
import org.example.privateclubqe.mapper.TicketMapper;
import org.example.privateclubqe.model.Participant;
import org.example.privateclubqe.model.Ticket;
import org.example.privateclubqe.repository.ParticipantsRepository;
import org.example.privateclubqe.repository.TicketsRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketsRepository ticketsRepository;
    private final ParticipantsRepository participantsRepository;
    private final TicketMapper ticketMapper;

    @Transactional
    public TicketResponse create(TicketRequest request) {
        Participant participant = participantsRepository.findById(request.participantId())
                .orElseThrow(() -> new TicketNotFoundException("Участник не найден"));

        Ticket saved = ticketsRepository.save(new Ticket(participant));

        return ticketMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<TicketResponse> getTicketsByIdParticipant(Long id) {
        return ticketMapper.toListResponse(ticketsRepository.findAllByParticipant_Id(id));
    }

    @Transactional(readOnly = true)
    public Page<TicketResponse> getAllTickets(Pageable pageable) {
        return ticketsRepository.findAll(pageable).map(ticketMapper::toResponse);
    }

    @Transactional
    public void remove(Long id) {
         Ticket ticket = ticketsRepository.findById(id).orElseThrow(
                () -> new TicketNotFoundException("Билет с таким" + id + "не найден")
        );
        ticketsRepository.delete(ticket);
    }

    @Transactional
    public TicketResponse update(Long id) {
        Ticket ticket = ticketsRepository.findTicketById(id)
                .orElseThrow(() -> new TicketNotFoundException("Билет не найден"));

        ticket.setQrToken(UUID.randomUUID());
        return ticketMapper.toResponse(ticket);
    }
}
