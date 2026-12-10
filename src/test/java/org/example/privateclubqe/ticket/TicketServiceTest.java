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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    @Mock
    private TicketsRepository ticketsRepository;

    @Mock
    private ParticipantsRepository participantsRepository;

    private TicketService ticketService;

    @BeforeEach
    void setUp() {
        ticketService = new TicketService(ticketsRepository, participantsRepository, Mappers.getMapper(TicketMapper.class));
    }

    @Test
    void create_shouldSaveTicketForParticipantAndReturnGeneratedToken() {
        Participant participant = new Participant("Петрович", "Иванов", "Иван");
        participant.setId(7L);
        when(participantsRepository.findById(7L)).thenReturn(Optional.of(participant));
        when(ticketsRepository.save(any(Ticket.class))).thenAnswer(invocation -> {
            Ticket ticket = invocation.getArgument(0);
            ReflectionTestUtils.setField(ticket, "id", 12L);
            return ticket;
        });

        TicketResponse response = ticketService.create(new TicketRequest(7L));

        ArgumentCaptor<Ticket> captor = ArgumentCaptor.forClass(Ticket.class);
        verify(ticketsRepository).save(captor.capture());
        Ticket saved = captor.getValue();
        assertSame(participant, saved.getParticipant());
        assertNotNull(saved.getQrToken());
        assertEquals(new TicketResponse(12L, 7L, saved.getQrToken()), response);
    }

    @Test
    void create_shouldThrowExceptionWithoutSaving_whenParticipantIsMissing() {
        when(participantsRepository.findById(7L)).thenReturn(Optional.empty());

        TicketNotFoundException exception = assertThrows(
                TicketNotFoundException.class, () -> ticketService.create(new TicketRequest(7L))
        );

        assertEquals("Участник не найден", exception.getMessage());
        verifyNoInteractions(ticketsRepository);
    }

    @Test
    void getTicketsByIdParticipant_shouldReturnOnlyTicketsFromParticipantQuery() {
        Ticket first = persistedTicket(12L, 7L);
        Ticket second = persistedTicket(13L, 7L);
        when(ticketsRepository.findAllByParticipant_Id(7L)).thenReturn(List.of(first, second));

        assertEquals(
                List.of(new TicketResponse(12L, 7L, first.getQrToken()), new TicketResponse(13L, 7L, second.getQrToken())),
                ticketService.getTicketsByIdParticipant(7L)
        );
    }

    @Test
    void getTicketsByIdParticipant_shouldReturnEmptyList_whenThereAreNoTickets() {
        when(ticketsRepository.findAllByParticipant_Id(7L)).thenReturn(List.of());

        assertEquals(List.of(), ticketService.getTicketsByIdParticipant(7L));
    }

    @Test
    void getAllTickets_shouldMapPageAndKeepPagination() {
        PageRequest pageable = PageRequest.of(1, 2, Sort.by("id"));
        Ticket first = persistedTicket(12L, 7L);
        Ticket second = persistedTicket(13L, 8L);
        when(ticketsRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(first, second), pageable, 5));

        Page<TicketResponse> response = ticketService.getAllTickets(pageable);

        List<TicketResponse> expected = List.of(
                new TicketResponse(12L, 7L, first.getQrToken()),
                new TicketResponse(13L, 8L, second.getQrToken())
        );
        assertEquals(new PageImpl<>(expected, pageable, 5), response);
    }

    @Test
    void getAllTickets_shouldReturnEmptyPage_whenNoTicketsAreFound() {
        PageRequest pageable = PageRequest.of(0, 10);
        when(ticketsRepository.findAll(pageable)).thenReturn(Page.empty(pageable));

        assertEquals(Page.empty(pageable), ticketService.getAllTickets(pageable));
    }

    @Test
    void update_shouldReplaceTokenAndReturnItForTheSameTicket() {
        Ticket ticket = persistedTicket(12L, 7L);
        UUID oldToken = ticket.getQrToken();
        when(ticketsRepository.findTicketById(12L)).thenReturn(Optional.of(ticket));

        TicketResponse response = ticketService.update(12L);

        assertNotNull(ticket.getQrToken());
        assertNotEquals(oldToken, ticket.getQrToken());
        assertEquals(new TicketResponse(12L, 7L, ticket.getQrToken()), response);
    }

    @Test
    void update_shouldThrowException_whenTicketIsMissing() {
        when(ticketsRepository.findTicketById(12L)).thenReturn(Optional.empty());

        TicketNotFoundException exception = assertThrows(
                TicketNotFoundException.class, () -> ticketService.update(12L)
        );

        assertEquals("Билет не найден", exception.getMessage());
    }

    @Test
    void remove_shouldDeleteTicketById() {
        ticketService.remove(12L);

        verify(ticketsRepository).deleteById(12L);
    }

    private Ticket persistedTicket(long id, long participantId) {
        Participant participant = new Participant();
        participant.setId(participantId);
        Ticket ticket = new Ticket(participant);
        ReflectionTestUtils.setField(ticket, "id", id);
        return ticket;
    }
}
