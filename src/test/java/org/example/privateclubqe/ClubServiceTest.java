package org.example.privateclubqe;

import org.example.privateclubqe.dto.ClubResponse;
import org.example.privateclubqe.model.Participant;
import org.example.privateclubqe.model.Ticket;
import org.example.privateclubqe.repository.TicketsRepository;
import org.example.privateclubqe.service.ClubService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
public class ClubServiceTest {

    @Mock
    private TicketsRepository repository;

    @InjectMocks
    private ClubService service;

    @Test
    void checkQr_shouldReturnParticipantData_whenQrIsValid() {
        UUID uuid = UUID.randomUUID();

        Participant participant = new Participant("fatherland", "surname", "name");

        Ticket ticket = new Ticket(participant);
        ticket.setQrToken(uuid);

        when(repository.findByQrToken(uuid)).thenReturn(Optional.of(ticket));

        ClubResponse response = service.checkQr(uuid);

        assertEquals("name", response.name());
        assertEquals("fatherland", response.fatherland());
        assertEquals("surname", response.surname());
    }
}
