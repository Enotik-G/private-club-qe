package org.example.privateclubqe.ticket;

import org.example.privateclubqe.controller.TicketsController;
import org.example.privateclubqe.dto.TicketResponse;
import org.example.privateclubqe.service.TicketService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

@WebMvcTest(TicketsController.class)
public class TicketControllerTest {


    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    TicketService ticketService;

    @Test
    void getAllTicket_ResponseValidPage() throws Exception {
        Page<TicketResponse> page = new PageImpl<>(
                List.of(
                        new TicketResponse(0L, 0L, UUID.randomUUID()),
                        new TicketResponse(1L, 1L, UUID.randomUUID())
                ),
                PageRequest.of(0, 2), 2
        );

        when(ticketService.getAllTickets(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/v1/tickets/all")
                .param("page", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(1));

    }
}
