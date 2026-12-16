package org.example.privateclubqe.service;

import lombok.RequiredArgsConstructor;
import org.example.privateclubqe.dto.ClubResponse;
import org.example.privateclubqe.exeption.TicketNotFoundException;
import org.example.privateclubqe.logger.LogExecution;
import org.example.privateclubqe.model.Participant;
import org.example.privateclubqe.model.Ticket;
import org.example.privateclubqe.repository.TicketsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ClubService {
    private final TicketsRepository ticketsRepository;

    @Transactional
    @LogExecution
    public ClubResponse checkQr(UUID qr) {
        Ticket ticket = ticketsRepository.findByQrToken(qr)
                .orElseThrow(() -> new TicketNotFoundException("QR-код недействителен, вход запрещён"));
        ticket.setQrToken(UUID.randomUUID());
        Participant participant = ticket.getParticipant();
        return new ClubResponse(participant.getSurname(), participant.getName(), participant.getFatherland());
    }
}
