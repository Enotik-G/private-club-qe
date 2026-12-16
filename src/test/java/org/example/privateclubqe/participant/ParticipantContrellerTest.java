package org.example.privateclubqe.participant;

import org.example.privateclubqe.controller.ParticipantsController;
import org.example.privateclubqe.dto.ParticipantResponse;
import org.example.privateclubqe.service.ParticipantsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.*;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ParticipantsController.class)
public class ParticipantContrellerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    ParticipantsService participantsService;

    @Test
    void getAllParticipantTest_ResponseValidPage() throws Exception {
        Page<ParticipantResponse> page = new PageImpl<>(List.of(
                new ParticipantResponse(0L, "Ilya", "Testov", "Alexandrovich", List.of()),
                new ParticipantResponse(1L, "Vanya", "Testov", "ILyach", List.of()
                )),
                PageRequest.of(0, 10),
                2);

        when(participantsService.getAll(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/v1/participant/all")
                        .param("page", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(1));

    }

//    @Test
//    void getById_ResponseValidEntity() throws Exception {
//        ParticipantResponse response =
//                new ParticipantResponse(0L, "Ilya", "Testov", "Alexandrovich", List.of());
//
//        when(participantsService.getById(any(Long.class))).thenReturn(response);
//
//        mockMvc.perform(get("/api/v1/participant/1"))
//    }


}
