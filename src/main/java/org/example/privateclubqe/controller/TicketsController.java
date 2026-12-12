package org.example.privateclubqe.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.privateclubqe.dto.TicketRequest;
import org.example.privateclubqe.dto.TicketResponse;
import org.example.privateclubqe.service.TicketService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tickets")
@RequiredArgsConstructor
public class TicketsController {

    private final TicketService ticketService;

    @PostMapping
    public ResponseEntity<TicketResponse> create(@Valid @RequestBody TicketRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ticketService.create(request));
    }

    @GetMapping("/participant/{id}")
    public ResponseEntity<List<TicketResponse>> getTicketsByParticipantsId(@PathVariable("id") Long id) {
        return ResponseEntity.ok(ticketService.getTicketsByIdParticipant(id));
    }

    @GetMapping("/all")
    public ResponseEntity<Page<TicketResponse>> getAll(@PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(ticketService.getAllTickets(pageable));
    }

    @PutMapping("/used/{id}")
    public ResponseEntity<TicketResponse> update(@PathVariable("id") Long id) {
        return ResponseEntity.ok(ticketService.update(id));
    }

    @DeleteMapping("/remove/{id}")
    public ResponseEntity<Void> remove(@PathVariable("id") Long id) {
        ticketService.remove(id);
        return ResponseEntity.noContent().build();
    }

}
