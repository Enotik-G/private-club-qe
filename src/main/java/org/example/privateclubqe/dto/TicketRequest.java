package org.example.privateclubqe.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record TicketRequest(
        @NotNull(message = "ID участника обязателен")
        @Positive(message = "ID участника должен быть положительным")
        Long participantId) {
}