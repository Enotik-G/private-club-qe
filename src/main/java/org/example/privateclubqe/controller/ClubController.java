package org.example.privateclubqe.controller;

import lombok.RequiredArgsConstructor;
import org.example.privateclubqe.dto.ClubRequest;
import org.example.privateclubqe.dto.ClubResponse;
import org.example.privateclubqe.dto.TicketRequest;
import org.example.privateclubqe.service.ClubService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/club")
@RequiredArgsConstructor
public class ClubController {
    private final ClubService clubService;

    @PostMapping("/{id}")
    public ResponseEntity<ClubResponse> checkQr(@RequestBody ClubRequest request) {
        return ResponseEntity.ok(clubService.checkQr(request.uuid()));
    }

}
