package org.example.privateclubqe.controller;

import lombok.RequiredArgsConstructor;
import org.example.privateclubqe.dto.ParticipantRequest;
import org.example.privateclubqe.dto.ParticipantResponse;
import org.example.privateclubqe.service.ParticipantsService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/participant")
@RequiredArgsConstructor
public class ParticipantsController {

    private final ParticipantsService participantsService;

    @GetMapping()
    public ResponseEntity<List<ParticipantResponse>> getAllParticipant() {
        return ResponseEntity.ok(participantsService.getAllParticipants());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ParticipantResponse createParticipant(@RequestBody ParticipantRequest request) {
        return participantsService.create(request);
    }

}
