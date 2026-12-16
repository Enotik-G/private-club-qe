package org.example.privateclubqe.club;

import org.example.privateclubqe.dto.ClubResponse;
import org.example.privateclubqe.exeption.TicketNotFoundException;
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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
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

    @Test
    void checkQr_shouldChangeQrToken_whenQrIsValid() {
        UUID uuid = UUID.randomUUID();

        Participant participant = new Participant("fatherland", "surname", "name");

        Ticket ticket = new Ticket(participant);
        ticket.setQrToken(uuid);

        when(repository.findByQrToken(uuid)).thenReturn(Optional.of(ticket));

        service.checkQr(uuid);

        assertNotNull(ticket.getQrToken());
        assertNotEquals(uuid, ticket.getQrToken());
    }

    @Test
    void checkQr_shouldThrowException_whenQrIsInvalid() {
        UUID uuid = UUID.randomUUID();

        when(repository.findByQrToken(uuid)).thenReturn(Optional.empty());

        TicketNotFoundException exception =  assertThrows(TicketNotFoundException.class, () -> service.checkQr(uuid ));
        assertEquals("QR-код недействителен, вход запрещён", exception.getMessage());

    }
}
