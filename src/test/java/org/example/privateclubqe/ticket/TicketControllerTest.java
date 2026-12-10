package org.example.privateclubqe.ticket;

import org.example.privateclubqe.controller.TicketsController;
import org.example.privateclubqe.dto.TicketRequest;
import org.example.privateclubqe.dto.TicketResponse;
import org.example.privateclubqe.exeption.TicketNotFoundException;
import org.example.privateclubqe.service.TicketService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TicketsController.class)
public class TicketControllerTest {

    private static final String BASE_URL = "/api/v1/tickets";
    private static final String TICKET_BODY = """
            {"participantId": 7}
            """;
    private static final UUID QR_TOKEN = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TicketService ticketService;

    @Test
    void create_shouldReturnCreatedTicket() throws Exception {
        when(ticketService.create(new TicketRequest(7L))).thenReturn(new TicketResponse(12L, 7L, QR_TOKEN));

        mockMvc.perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content(TICKET_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(12))
                .andExpect(jsonPath("$.participantId").value(7))
                .andExpect(jsonPath("$.qrToken").value(QR_TOKEN.toString()));
    }

    @Test
    void create_shouldReturnNotFound_whenParticipantIsMissing() throws Exception {
        String message = "Участник не найден";
        when(ticketService.create(new TicketRequest(7L))).thenThrow(new TicketNotFoundException(message));

        mockMvc.perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content(TICKET_BODY))
                .andExpect(status().isNotFound())
                .andExpect(content().string(message));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{}", "{\"participantId\": null}", "{\"participantId\": 0}",
            "{\"participantId\": -1}", "{\"participantId\": \"invalid\"}"
    })
    void create_shouldReturnBadRequest_whenParticipantIdIsInvalid(String body) throws Exception {
        mockMvc.perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(ticketService);
    }

    @Test
    void getByParticipant_shouldReturnTickets() throws Exception {
        when(ticketService.getTicketsByIdParticipant(7L)).thenReturn(List.of(
                new TicketResponse(12L, 7L, QR_TOKEN)
        ));

        mockMvc.perform(get(BASE_URL + "/participant/{id}", 7))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(12))
                .andExpect(jsonPath("$[0].participantId").value(7))
                .andExpect(jsonPath("$[0].qrToken").value(QR_TOKEN.toString()));
    }

    @Test
    void getByParticipant_shouldReturnEmptyList_whenThereAreNoTickets() throws Exception {
        when(ticketService.getTicketsByIdParticipant(7L)).thenReturn(List.of());

        mockMvc.perform(get(BASE_URL + "/participant/{id}", 7))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void getAll_shouldReturnPageWithRequestedPaginationAndSort() throws Exception {
        PageRequest pageable = PageRequest.of(1, 2, Sort.by(Sort.Direction.DESC, "id"));
        List<TicketResponse> tickets = List.of(
                new TicketResponse(12L, 7L, QR_TOKEN),
                new TicketResponse(11L, 8L, UUID.fromString("123e4567-e89b-12d3-a456-426614174001"))
        );
        when(ticketService.getAllTickets(pageable)).thenReturn(new PageImpl<>(tickets, pageable, 5));

        mockMvc.perform(get(BASE_URL + "/all")
                        .param("page", "1")
                        .param("size", "2")
                        .param("sort", "id,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].id").value(12))
                .andExpect(jsonPath("$.content[0].participantId").value(7))
                .andExpect(jsonPath("$.content[0].qrToken").value(QR_TOKEN.toString()))
                .andExpect(jsonPath("$.content[1].id").value(11))
                .andExpect(jsonPath("$.number").value(1))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements").value(5))
                .andExpect(jsonPath("$.totalPages").value(3));
    }

    @Test
    void getAll_shouldUseDefaultPageSize_whenParametersAreMissing() throws Exception {
        PageRequest pageable = PageRequest.of(0, 10);
        when(ticketService.getAllTickets(pageable)).thenReturn(Page.empty(pageable));

        mockMvc.perform(get(BASE_URL + "/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.size").value(10));
    }

    @Test
    void update_shouldReturnTicketWithNewQrToken() throws Exception {
        when(ticketService.update(12L)).thenReturn(new TicketResponse(12L, 7L, QR_TOKEN));

        mockMvc.perform(put(BASE_URL + "/used/{id}", 12))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(12))
                .andExpect(jsonPath("$.participantId").value(7))
                .andExpect(jsonPath("$.qrToken").value(QR_TOKEN.toString()));
    }

    @Test
    void update_shouldReturnNotFound_whenTicketIsMissing() throws Exception {
        String message = "Билет не найден";
        when(ticketService.update(12L)).thenThrow(new TicketNotFoundException(message));

        mockMvc.perform(put(BASE_URL + "/used/{id}", 12))
                .andExpect(status().isNotFound())
                .andExpect(content().string(message));
    }

    @Test
    void remove_shouldReturnNoContent() throws Exception {
        mockMvc.perform(delete(BASE_URL + "/remove/{id}", 12))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(ticketService).remove(12L);
    }
}
