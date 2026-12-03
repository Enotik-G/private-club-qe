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
@RequestMapping("api/v1/participant")
@RequiredArgsConstructor
public class ParticipantsController {

    private final ParticipantsService participantsService;

    @GetMapping
    public ResponseEntity<List<ParticipantResponse>> getAllParticipant() {
        return ResponseEntity.ok(participantsService.getAll());
    }

    @GetMapping("/{id}")
    public ParticipantResponse getById(@PathVariable("id") Long id) {
        return participantsService.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ParticipantResponse create(@RequestBody ParticipantRequest request) {
        return participantsService.create(request);
    }

    @PutMapping("/{id}")
    public ParticipantResponse update(@PathVariable("id") Long id, @RequestBody ParticipantRequest request) {
        return participantsService.update(id, request);
    }

    @DeleteMapping("/remove/{id}")
    public void removeById(@PathVariable("id") Long id) {
        participantsService.remove(id);
    }



}
