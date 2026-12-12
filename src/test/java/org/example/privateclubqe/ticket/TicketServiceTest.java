package org.example.privateclubqe.ticket;

import org.example.privateclubqe.dto.TicketRequest;
import org.example.privateclubqe.dto.TicketResponse;
import org.example.privateclubqe.exeption.TicketNotFoundException;
import org.example.privateclubqe.mapper.TicketMapper;
import org.example.privateclubqe.model.Participant;
import org.example.privateclubqe.model.Ticket;
import org.example.privateclubqe.repository.ParticipantsRepository;
import org.example.privateclubqe.repository.TicketsRepository;
import org.example.privateclubqe.service.TicketService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TicketServiceTest {
    @Mock
    TicketsRepository ticketsRepository;

    @Mock
    ParticipantsRepository participantsRepository;

    @Mock
    TicketMapper ticketMapper;

    @InjectMocks
    TicketService ticketService;

    @Test
    void remove_shouldDeleteParticipant_whenTicketExists() {
        Long id = 1L;
        Ticket ticket = new Ticket(new Participant());
        ticket.setId(id);
        when(ticketsRepository.findById(id)).thenReturn(Optional.of(ticket));
        ticketService.remove(id);

        verify(ticketService).remove(id);
    }

    @Test
    void remove_shouldThrowException_whenTicketNotFound() {
        Long id = 1L;
        when(ticketsRepository.findById(id)).thenReturn(Optional.empty());
        TicketNotFoundException exception = assertThrows(TicketNotFoundException.class, () -> ticketService.remove(id));

        assertEquals("Билет с таким" + id + "не найден", exception.getMessage());
        verify(ticketsRepository, never()).delete(any(Ticket.class));
    }

    @Test
    void create_shouldSaveAndReturnTicket() {
        Long id = 1L;
        UUID qr = UUID.randomUUID();
        Participant participant = new Participant("Testovich", "Testov", "Test");
        Ticket ticket = new Ticket(participant);

        ticket.setId(id);
        ticket.setQrToken(qr);

        TicketRequest request = new TicketRequest(id);
        TicketResponse expectedResponse = new TicketResponse(id, id, qr);

        when(participantsRepository.findById(id)).thenReturn(Optional.of(participant));
        when(ticketsRepository.save(any(Ticket.class))).thenReturn(ticket);
        when(ticketMapper.toResponse(ticket)).thenReturn(expectedResponse);


        TicketResponse response = ticketService.create(request);
        ArgumentCaptor<Ticket> captor = ArgumentCaptor.forClass(Ticket.class);

        verify(ticketsRepository).save(captor.capture());
        verify(ticketMapper).toResponse(ticket);
        verify(participantsRepository).findById(id);

        Ticket capture = captor.getValue();

        assertEquals(expectedResponse, response);
        assertNotNull(capture.getQrToken());
        assertEquals(participant, capture.getParticipant());
    }


}
