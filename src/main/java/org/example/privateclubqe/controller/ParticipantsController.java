package org.example.privateclubqe.controller;

import jakarta.validation.Valid;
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
    public ResponseEntity<ParticipantResponse> getById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(participantsService.getById(id));
    }

    @PostMapping
    public ResponseEntity<ParticipantResponse> create(@Valid @RequestBody ParticipantRequest request) {
        ParticipantResponse response = participantsService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ParticipantResponse> update(@PathVariable("id") Long id, @Valid @RequestBody ParticipantRequest request) {
        return ResponseEntity.ok(participantsService.update(id, request));
    }

    @DeleteMapping("/remove/{id}")
    public ResponseEntity<Void> removeById(@PathVariable("id") Long id) {
        participantsService.remove(id);
        return ResponseEntity.noContent().build();
    }



}
