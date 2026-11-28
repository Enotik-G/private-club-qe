package org.example.privateclubqe.service;

import lombok.RequiredArgsConstructor;
import org.example.privateclubqe.dto.ClubResponse;
import org.example.privateclubqe.model.Participant;
import org.example.privateclubqe.model.Tickets;
import org.example.privateclubqe.repository.TicketsRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ClubService {
    private final TicketsRepository ticketsRepository;

    @Transactional
    public ClubResponse checkQr(UUID qr) {
        Tickets ticket = ticketsRepository.findByQrToken(qr)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "QR-код недействителен, вход запрещён"));
        ticket.setQrToken(UUID.randomUUID());
        Participant participant = ticket.getParticipants();
        return new ClubResponse(participant.getName(), participant.getSurname(), participant.getFatherland());
    }
}
