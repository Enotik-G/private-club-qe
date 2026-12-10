package org.example.privateclubqe.participant;

import org.example.privateclubqe.controller.ParticipantsController;
import org.example.privateclubqe.dto.ParticipantRequest;
import org.example.privateclubqe.dto.ParticipantResponse;
import org.example.privateclubqe.dto.TicketResponse;
import org.example.privateclubqe.exeption.ParticipantNotFoundException;
import org.example.privateclubqe.service.ParticipantsService;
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

import static org.mockito.Mockito.doThrow;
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

@WebMvcTest(ParticipantsController.class)
class ParticipantsControllerTest {

    private static final String BASE_URL = "/api/v1/participant";
    private static final String NOT_FOUND_MESSAGE = "Участник c ID 7 не найден";
    private static final String PARTICIPANT_BODY = """
            {"name": "Иван", "surname": "Иванов", "fatherland": "Петрович"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ParticipantsService participantsService;

    @Test
    void getAll_shouldReturnPageWithRequestedPaginationAndSort() throws Exception {
        PageRequest pageable = PageRequest.of(1, 2, Sort.by(Sort.Direction.DESC, "surname"));
        List<ParticipantResponse> participants = List.of(
                new ParticipantResponse(7L, "Иван", "Иванов", "Петрович", List.of()),
                new ParticipantResponse(8L, "Анна", "Антонова", null, List.of())
        );
        when(participantsService.getAll(pageable)).thenReturn(new PageImpl<>(participants, pageable, 5));

        mockMvc.perform(get(BASE_URL + "/all")
                        .param("page", "1")
                        .param("size", "2")
                        .param("sort", "surname,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].id").value(7))
                .andExpect(jsonPath("$.content[1].id").value(8))
                .andExpect(jsonPath("$.number").value(1))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements").value(5))
                .andExpect(jsonPath("$.totalPages").value(3));
    }

    @Test
    void getAll_shouldUseDefaultPageSize_whenParametersAreMissing() throws Exception {
        PageRequest pageable = PageRequest.of(0, 10);
        when(participantsService.getAll(pageable)).thenReturn(Page.empty(pageable));

        mockMvc.perform(get(BASE_URL + "/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.size").value(10));
    }

    @Test
    void getById_shouldReturnParticipantWithTickets() throws Exception {
        UUID qrToken = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
        TicketResponse ticket = new TicketResponse(12L, 7L, qrToken);
        when(participantsService.getById(7L)).thenReturn(
                new ParticipantResponse(7L, "Иван", "Иванов", "Петрович", List.of(ticket))
        );

        mockMvc.perform(get(BASE_URL + "/{id}", 7))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.name").value("Иван"))
                .andExpect(jsonPath("$.surname").value("Иванов"))
                .andExpect(jsonPath("$.fatherland").value("Петрович"))
                .andExpect(jsonPath("$.tickets.length()").value(1))
                .andExpect(jsonPath("$.tickets[0].id").value(12))
                .andExpect(jsonPath("$.tickets[0].participantId").value(7))
                .andExpect(jsonPath("$.tickets[0].qrToken").value(qrToken.toString()));
    }

    @Test
    void getById_shouldReturnNotFound_whenParticipantIsMissing() throws Exception {
        when(participantsService.getById(7L)).thenThrow(new ParticipantNotFoundException(NOT_FOUND_MESSAGE));

        mockMvc.perform(get(BASE_URL + "/{id}", 7))
                .andExpect(status().isNotFound())
                .andExpect(content().string(NOT_FOUND_MESSAGE));
    }

    @Test
    void create_shouldReturnCreatedParticipant() throws Exception {
        ParticipantRequest request = new ParticipantRequest("Петрович", "Иванов", "Иван");
        when(participantsService.create(request)).thenReturn(
                new ParticipantResponse(7L, "Иван", "Иванов", "Петрович", List.of())
        );

        mockMvc.perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content(PARTICIPANT_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.name").value("Иван"))
                .andExpect(jsonPath("$.surname").value("Иванов"))
                .andExpect(jsonPath("$.fatherland").value("Петрович"))
                .andExpect(jsonPath("$.tickets").isEmpty());
    }

    @Test
    void update_shouldReturnUpdatedParticipant_whenFatherlandIsOmitted() throws Exception {
        ParticipantRequest request = new ParticipantRequest(null, "Петров", "Пётр");
        when(participantsService.update(7L, request)).thenReturn(
                new ParticipantResponse(7L, "Пётр", "Петров", null, List.of())
        );

        mockMvc.perform(put(BASE_URL + "/{id}", 7)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Пётр", "surname": "Петров"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.name").value("Пётр"))
                .andExpect(jsonPath("$.surname").value("Петров"))
                .andExpect(jsonPath("$.fatherland").isEmpty());
    }

    @Test
    void update_shouldReturnNotFound_whenParticipantIsMissing() throws Exception {
        ParticipantRequest request = new ParticipantRequest("Петрович", "Иванов", "Иван");
        when(participantsService.update(7L, request)).thenThrow(new ParticipantNotFoundException(NOT_FOUND_MESSAGE));

        mockMvc.perform(put(BASE_URL + "/{id}", 7)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(PARTICIPANT_BODY))
                .andExpect(status().isNotFound())
                .andExpect(content().string(NOT_FOUND_MESSAGE));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"surname\": \"Иванов\"}",
            "{\"name\": \"Иван\"}",
            "{\"name\": \"   \", \"surname\": \"Иванов\"}",
            "{\"name\": \"Иван\", \"surname\": \"\"}"
    })
    void createAndUpdate_shouldReturnBadRequest_whenNameOrSurnameIsInvalid(String body) throws Exception {
        mockMvc.perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
        mockMvc.perform(put(BASE_URL + "/{id}", 7).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(participantsService);
    }

    @Test
    void remove_shouldReturnNoContent() throws Exception {
        mockMvc.perform(delete(BASE_URL + "/remove/{id}", 7))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(participantsService).remove(7L);
    }

    @Test
    void remove_shouldReturnNotFound_whenParticipantIsMissing() throws Exception {
        doThrow(new ParticipantNotFoundException(NOT_FOUND_MESSAGE)).when(participantsService).remove(7L);

        mockMvc.perform(delete(BASE_URL + "/remove/{id}", 7))
                .andExpect(status().isNotFound())
                .andExpect(content().string(NOT_FOUND_MESSAGE));
    }
}
