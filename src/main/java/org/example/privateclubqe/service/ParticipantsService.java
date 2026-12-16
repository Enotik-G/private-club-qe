package org.example.privateclubqe.service;

import lombok.RequiredArgsConstructor;
import org.example.privateclubqe.dto.ParticipantRequest;
import org.example.privateclubqe.dto.ParticipantResponse;
import org.example.privateclubqe.exeption.ParticipantNotFoundException;
import org.example.privateclubqe.mapper.ParticipantMapper;
import org.example.privateclubqe.model.Participant;
import org.example.privateclubqe.repository.ParticipantsRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ParticipantsService {
    private final ParticipantsRepository participantsRepository;
    private final ParticipantMapper participantMapper;


    public ParticipantResponse create(ParticipantRequest request) {
        Participant participant = new Participant(
                request.fatherland(),
                request.surname(),
                request.name()
        );
        return participantMapper.toResponse(participantsRepository.save(participant));
    }

    @Transactional(readOnly = true)
    public ParticipantResponse getById(Long id) {
        Participant participant = participantsRepository.findById(id)
                .orElseThrow(() -> new ParticipantNotFoundException("Участник c ID " + id + " не найден"));

        return participantMapper.toResponse(participant);
    }

    @Transactional(readOnly = true)
    public Page<ParticipantResponse> getAll(Pageable pageable) {
        return participantsRepository.findAll(pageable).map(participantMapper::toResponse);
    }

    @Transactional
    public void remove(Long id) {
        Participant participant = participantsRepository.findById(id)
                .orElseThrow(() -> new ParticipantNotFoundException("Участник c ID " + id + " не найден"));
        participantsRepository.delete(participant);
    }

    @Transactional
    public ParticipantResponse update(Long id, ParticipantRequest request) {
        Participant participant = participantsRepository.findById(id)
                .orElseThrow(() -> new ParticipantNotFoundException("Участник c ID " + id + " не найден"));

        participant.setName(request.name());
        participant.setSurname(request.surname());
        participant.setFatherland(request.fatherland());

        return participantMapper.toResponse(participant);
    }
}
