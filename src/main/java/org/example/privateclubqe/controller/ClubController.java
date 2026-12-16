package org.example.privateclubqe.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.privateclubqe.dto.ClubRequest;
import org.example.privateclubqe.dto.ClubResponse;
import org.example.privateclubqe.service.ClubService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;



@RestController
@RequestMapping("/api/v1/club")
@RequiredArgsConstructor
public class ClubController {
    private final ClubService clubService;

    @PostMapping("/{id}")
    public ResponseEntity<ClubResponse> checkQr(@Valid @RequestBody ClubRequest request) {
        return ResponseEntity.ok(clubService.checkQr(request.uuid()));
    }

}
