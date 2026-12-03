package org.example.privateclubqe.controller;

import lombok.RequiredArgsConstructor;
import org.example.privateclubqe.dto.TicketRequest;
import org.example.privateclubqe.dto.TicketResponse;
import org.example.privateclubqe.service.TicketService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/tickets")
@RequiredArgsConstructor
public class TicketsController {

    private final TicketService ticketService;

    @PostMapping
    public TicketResponse create(@RequestBody TicketRequest request) {
        return ticketService.create(request);
    }

    @GetMapping("/participant/{id}")
    public List<TicketResponse> getTicketsByParticipantsId(@PathVariable("id") Long id) {
        return ticketService.getTicketsByIdParticipant(id);
    }

    @GetMapping("/all")
    public List<TicketResponse> getAll() {
        return ticketService.getAllTickets();
    }

    @PutMapping("/used/{id}")
    public TicketResponse update(@PathVariable("id") Long id) {
        return ticketService.update(id);
    }

    @DeleteMapping("/remove/{id}")
    public void remove(@PathVariable("id") Long id) {
        ticketService.remove(id);
    }

}
