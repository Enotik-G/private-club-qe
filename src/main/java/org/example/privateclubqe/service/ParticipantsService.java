package org.example.privateclubqe.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.example.privateclubqe.dto.ParticipantRequest;
import org.example.privateclubqe.dto.ParticipantResponse;
import org.example.privateclubqe.model.Participants;
import org.example.privateclubqe.repository.ParticipantsRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ParticipantsService {
    private final ParticipantsRepository participantsRepository;

    @Transactional
    public ParticipantResponse create(ParticipantRequest request) {
        Participants participant = new Participants(
                request.fatherland(),
                request.surname(),
                request.name()
        );
        return toResponse(participantsRepository.save(participant));
    }

    @Transactional()
    public List<ParticipantResponse> getAllParticipants() {
        return participantsRepository.findAll().stream().map(this::toResponse).toList();
    }

    private ParticipantResponse toResponse(Participants participants) {
        return new ParticipantResponse(participants.getId(), participants.getName(), participants.getSurname(),
                participants.getFatherland(), participants.getTickets());
    }



}
