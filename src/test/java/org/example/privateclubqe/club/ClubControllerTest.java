package org.example.privateclubqe.club;

import org.example.privateclubqe.controller.ClubController;
import org.example.privateclubqe.dto.ClubResponse;
import org.example.privateclubqe.exeption.TicketNotFoundException;
import org.example.privateclubqe.service.ClubService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ClubController.class)
public class ClubControllerTest {

    private static final String CHECK_URL = "/api/v1/club/1";
    private static final UUID QR_TOKEN = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ClubService clubService;

    @Test
    void checkQr_shouldReturnParticipantData_whenTokenIsValid() throws Exception {
        when(clubService.checkQr(QR_TOKEN)).thenReturn(new ClubResponse("Иванов", "Иван", "Петрович"));

        mockMvc.perform(post(CHECK_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"uuid": "%s"}
                                """.formatted(QR_TOKEN)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.surname").value("Иванов"))
                .andExpect(jsonPath("$.name").value("Иван"))
                .andExpect(jsonPath("$.fatherland").value("Петрович"));
    }

    @Test
    void checkQr_shouldReturnNotFound_whenTokenIsUnknown() throws Exception {
        String message = "QR-код недействителен, вход запрещён";
        when(clubService.checkQr(QR_TOKEN)).thenThrow(new TicketNotFoundException(message));

        mockMvc.perform(post(CHECK_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"uuid": "%s"}
                                """.formatted(QR_TOKEN)))
                .andExpect(status().isNotFound())
                .andExpect(content().string(message));
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{\"uuid\": null}", "{\"uuid\": \"invalid\"}"})
    void checkQr_shouldReturnBadRequest_whenRequestHasNoValidUuid(String body) throws Exception {
        mockMvc.perform(post(CHECK_URL).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(clubService);
    }

    @Test
    void checkQr_shouldReturnBadRequest_whenBodyIsMissing() throws Exception {
        mockMvc.perform(post(CHECK_URL).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(clubService);
    }
}
