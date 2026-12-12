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
import org.springframework.data.domain.PageRequest;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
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
        Long ticketId = 1L;
        Long participantId = 1L;

        UUID qr = UUID.randomUUID();
        Participant participant = new Participant("Testovich", "Testov", "Test");
        Ticket ticket = new Ticket(participant);

        ticket.setId(ticketId);
        ticket.setQrToken(qr);

        TicketRequest request = new TicketRequest(ticketId);
        TicketResponse expectedResponse = new TicketResponse(ticketId, participantId, qr);

        when(participantsRepository.findById(ticketId)).thenReturn(Optional.of(participant));
        when(ticketsRepository.save(any(Ticket.class))).thenReturn(ticket);
        when(ticketMapper.toResponse(ticket)).thenReturn(expectedResponse);


        TicketResponse response = ticketService.create(request);
        ArgumentCaptor<Ticket> captor = ArgumentCaptor.forClass(Ticket.class);

        verify(ticketsRepository).save(captor.capture());
        verify(ticketMapper).toResponse(ticket);
        verify(participantsRepository).findById(ticketId);

        Ticket capture = captor.getValue();

        assertEquals(expectedResponse, response);
        assertNotNull(capture.getQrToken());
        assertEquals(participant, capture.getParticipant());
    }

    @Test
    void getAllTickets_shouldReturnPageOfTickets() {
        Participant participant = new Participant();
        Participant participant1 = new Participant();
        participant.setId(1L);
        participant.setId(2L);

        List<Ticket> tickets = List.of(
                new Ticket(participant),
                new Ticket(participant1)
        );

        tickets.getFirst().setId(1L);
        tickets.getLast().setId(2L);

        UUID qr1 = tickets.getFirst().getQrToken();
        UUID qr2 = tickets.getLast().getQrToken();

        List<TicketResponse> expectedResponse = List.of(
                new TicketResponse(1L, 1L, qr1),
                new TicketResponse(2L, 2L, qr2)
        );

        Pageable pageable = PageRequest.of(0, 10);
        Page<Ticket> page = new PageImpl<>(
                tickets,
                pageable,
                tickets.size()
        );

        when(ticketsRepository.findAll(pageable)).thenReturn(page);
        when(ticketMapper.toResponse(tickets.getFirst())).thenReturn(expectedResponse.getFirst());
        when(ticketMapper.toResponse(tickets.getLast())).thenReturn(expectedResponse.getLast());

        Page<TicketResponse> response = ticketService.getAllTickets(pageable);

        verify(ticketsRepository).findAll(pageable);
        verify(ticketMapper).toResponse(tickets.getFirst());
        verify(ticketMapper).toResponse(tickets.getLast());

        assertEquals(expectedResponse, response.getContent());
        assertEquals(2, response.getTotalElements());
        assertEquals(1, response.getTotalPages());
        assertEquals(0, response.getNumber());
        assertEquals(10, response.getSize());
    }

}
