package org.example.privateclubqe.controller;

import lombok.RequiredArgsConstructor;
import org.example.privateclubqe.dto.TicketRequest;
import org.example.privateclubqe.dto.TicketResponse;
import org.example.privateclubqe.service.TicketService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("tickets")
@RequiredArgsConstructor
public class TicketsController {

    private final TicketService ticketService;

    @PostMapping
    public TicketResponse create(@RequestBody TicketRequest request) {
        return ticketService.create(request);
    }

}
