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

        Participant captured = captor.getValue();

        assertEquals(expectedResponse, response);
        assertEquals("Test", captured.getName());
        assertEquals("Testov", captured.getSurname());
        assertEquals("Testovich", captured.getFatherland());

    }


}
