package org.example.privateclubqe.controller;


import lombok.RequiredArgsConstructor;
import org.example.privateclubqe.dto.ClubResponse;
import org.example.privateclubqe.service.ClubService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/club")
@RequiredArgsConstructor
public class ClubController {
    private final ClubService clubService;

    @PutMapping("/{id}")
    public ClubResponse checkQr(@PathVariable("id") UUID qr) {
        return clubService.checkQr(qr);
    }

}
