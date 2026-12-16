package org.example.privateclubqe.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record ClubRequest(
        @NotNull(message = "QR - обязателен")
        UUID uuid
) {
}
