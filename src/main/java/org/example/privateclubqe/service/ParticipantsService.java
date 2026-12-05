package org.example.privateclubqe.service;

import lombok.RequiredArgsConstructor;
import org.example.privateclubqe.dto.ParticipantRequest;
import org.example.privateclubqe.dto.ParticipantResponse;
import org.example.privateclubqe.dto.TicketResponse;
import org.example.privateclubqe.exeption.ParticipantNotFoundException;
import org.example.privateclubqe.model.Participant;
import org.example.privateclubqe.repository.ParticipantsRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ParticipantsService {
    private final ParticipantsRepository participantsRepository;


    public ParticipantResponse create(ParticipantRequest request) {
        Participant participant = new Participant(
                request.fatherland(),
                request.surname(),
                request.name()
        );
        return toResponse(participantsRepository.save(participant));
    }

    public ParticipantResponse getById(Long id) {
        return participantsRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ParticipantNotFoundException(HttpStatus.NOT_FOUND, "Участник c ID " + id + " не найден"));
    }

    public List<ParticipantResponse> getAll() {
        return participantsRepository.findAll().stream().map(this::toResponse).toList();
    }

    public void remove(Long id) {
        Participant participant = participantsRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Пользователь не найден"));
        participantsRepository.delete(participant);
    }

    public ParticipantResponse update(Long id, ParticipantRequest request) {
        Participant participant = participantsRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Участник не найден"
                ));

        participant.setName(request.name());
        participant.setSurname(request.surname());
        participant.setFatherland(request.fatherland());

        Participant participantSave = participantsRepository.save(participant);

        return toResponse(participantSave);
    }

    private ParticipantResponse toResponse(Participant participants) {
        List<TicketResponse> tickets = participants.getTickets().stream()
                .map(ticket -> new TicketResponse(ticket.getId(), participants.getId(), ticket.getQrToken())).toList();

        return new ParticipantResponse(participants.getId(), participants.getName(), participants.getSurname(),
                participants.getFatherland(), tickets);
    }



}
