package org.example.privateclubqe.participant;

import org.example.privateclubqe.dto.ParticipantRequest;
import org.example.privateclubqe.dto.ParticipantResponse;
import org.example.privateclubqe.exeption.ParticipantNotFoundException;
import org.example.privateclubqe.mapper.ParticipantMapper;
import org.example.privateclubqe.model.Participant;
import org.example.privateclubqe.repository.ParticipantsRepository;
import org.example.privateclubqe.service.ParticipantsService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ParticipantsServiceTest {

    @Mock
    private ParticipantsRepository participantsRepository;

    @Mock
    private ParticipantMapper participantMapper;

    @InjectMocks
    private ParticipantsService participantsService;

    @Test
    void remove_shouldDeleteParticipant_whenParticipantExists() {
        Long id = 0L;
        Participant participant = new Participant("Testovich", "Testov", "Test");
        participant.setId(id);

        when(participantsRepository.findById(id)).thenReturn(Optional.of(participant));

        participantsService.remove(id);

        verify(participantsRepository).delete(participant);
    }

    @Test
    void remove_shouldThrowException_whenParticipantNotFound() {
        Long id = 0L;
        when(participantsRepository.findById(id)).thenReturn(Optional.empty());

        ParticipantNotFoundException exception =
                assertThrows(ParticipantNotFoundException.class, () -> participantsService.remove(id));

        assertEquals("Участник c ID " + id + " не найден", exception.getMessage());
        verify(participantsRepository, never()).delete(any());
    }

    @Test
    void create_shouldSaveAndReturnParticipant() {
        Long id = 0L;

        Participant participant = new Participant("Testovich", "Testov", "Test");
        participant.setId(id);
        ParticipantRequest request = new ParticipantRequest(
                participant.getFatherland(),
                participant.getSurname(),
                participant.getName()
        );

        ParticipantResponse expectedResponse =
                new ParticipantResponse(id, "Test", "Testov", "Testovich", List.of());

        when(participantsRepository.save(any(Participant.class))).thenReturn(participant);
        when(participantMapper.toResponse(participant)).thenReturn(expectedResponse);

        ParticipantResponse response = participantsService.create(request);
        ArgumentCaptor<Participant> captor = ArgumentCaptor.forClass(Participant.class);

        verify(participantsRepository).save(captor.capture());
        verify(participantMapper).toResponse(participant);

        Participant captured = captor.getValue();

        assertEquals(expectedResponse, response);
        assertEquals("Test", captured.getName());
        assertEquals("Testov", captured.getSurname());
        assertEquals("Testovich", captured.getFatherland());

    }

    @Test
    void getAll_shouldReturnPageOfParticipants() {
        List<Participant> participants = List.of(
                new Participant(),
                new Participant("Testovich", "Testov", "Test")
        );
        participants.getFirst().setId(0L);
        participants.getLast().setId(1L);

        List<ParticipantResponse> expectedResponce = List.of(
                new ParticipantResponse(0L,"Test", "Testov", "Testovich", List.of()),
                new ParticipantResponse(1L, "Test1", "Testov1", "Testovich1", List.of())
        );

        Pageable pageable = PageRequest.of(0, 10);
        Page<Participant> page = new PageImpl<>(
                participants,
                pageable,
                participants.size()
        );

        when(participantsRepository.findAll(pageable)).thenReturn(page);
        when(participantMapper.toResponse(participants.getFirst())).thenReturn(expectedResponce.getFirst());
        when(participantMapper.toResponse(participants.getLast())).thenReturn(expectedResponce.getLast());

        Page<ParticipantResponse> response = participantsService.getAll(pageable);

        verify(participantsRepository).findAll(pageable);
        verify(participantMapper).toResponse(participants.getFirst());
        verify(participantMapper).toResponse(participants.getLast());

        assertEquals(expectedResponce, response.getContent());

        assertEquals(2, response.getTotalElements());
        assertEquals(1, response.getTotalPages());
        assertEquals(0, response.getNumber());
        assertEquals(10, response.getSize());

    }

    @Test
    void getById_shouldReturnParticipantById() {
        Long id = 1L;

        Participant participant = new Participant("Fatherland", "surname", "name");
        participant.setId(id);
        ParticipantResponse expectedResponse = new ParticipantResponse(
                id, "Name", "Surname", "Fatherland", List.of()
        );

        when(participantsRepository.findById(id)).thenReturn(Optional.of(participant));
        when(participantMapper.toResponse(participant)).thenReturn(expectedResponse);

        ParticipantResponse response = participantsService.getById(id);

        verify(participantsRepository).findById(id);
        verify(participantMapper).toResponse(participant);

        assertEquals(expectedResponse, response);
    }

    @Test
    void getById_shouldThrowException_whenParticipantNotFound() {
        Long id = 1L;
        when(participantsRepository.findById(id)).thenReturn(Optional.empty());

        ParticipantNotFoundException exception = assertThrows(
                ParticipantNotFoundException.class, () -> participantsService.getById(id)
        );

        assertEquals("Участник c ID " + id + " не найден", exception.getMessage());
        verifyNoInteractions(participantMapper);
        verify(participantsRepository).findById(id);
    }

    @Test
    void update_shouldReturnUpdatedParticipant() {
        Long id = 1L;
        Participant participant = new Participant("Fatherland", "Surname", "Name");
        participant.setId(id);

        ParticipantResponse expectedResponse = new ParticipantResponse(
                id, "Update", "Updatov", "Updatovich", List.of()
        );

        ParticipantRequest requestUpdate = new ParticipantRequest(
                "Updatovich",
                "Updatov",
                "Update"
        );

        when(participantsRepository.findById(id)).thenReturn(Optional.of(participant));
        when(participantsRepository.save(any(Participant.class))).thenReturn(participant);
        when(participantMapper.toResponse(participant)).thenReturn(expectedResponse);

        ArgumentCaptor<Participant> captor = ArgumentCaptor.forClass(Participant.class);

        ParticipantResponse response = participantsService.update(id, requestUpdate);

        verify(participantMapper).toResponse(participant);
        verify(participantsRepository).save(captor.capture());
        verify(participantsRepository).findById(id);

        Participant captured = captor.getValue();

        assertEquals(expectedResponse, response);
        assertEquals(requestUpdate.fatherland(), captured.getFatherland());
        assertEquals(requestUpdate.name(), captured.getName());
        assertEquals(requestUpdate.surname(), captured.getSurname());

    }

    @Test
    void update_shouldReturnUpdatedParticipantNotFound() {
        Long id = 1L;

        ParticipantRequest request = new ParticipantRequest(
                "Testovich", "Testov", "Test"
        );

        when(participantsRepository.findById(id)).thenReturn(Optional.empty());
        ParticipantNotFoundException exception =
                assertThrows(ParticipantNotFoundException.class, () -> participantsService.update(id, request));

        assertEquals("Участник c ID " + id + " не найден", exception.getMessage());
        verifyNoInteractions(participantMapper);
        verify(participantsRepository).findById(id);
        verify(participantsRepository, never()).save(any(Participant.class));
    }


}
