package org.example.privateclubqe.participant;

import org.example.privateclubqe.dto.ParticipantResponse;
import org.example.privateclubqe.model.Participant;
import org.example.privateclubqe.repository.ParticipantsRepository;
import org.example.privateclubqe.service.ParticipantsService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ParticipantsServiceTest {

    @Mock
    private ParticipantsRepository participantsRepository;

    @InjectMocks
    private ParticipantsService participantsService;


    @Test
    void createParticipantTest() {
        ParticipantResponse response =
                new ParticipantResponse(0L, "name", "SURNAME", "fatherland", List.of());
        when(participantsRepository.save(any(Participant.class)));



    }


}
