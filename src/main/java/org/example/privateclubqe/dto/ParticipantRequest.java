package org.example.privateclubqe.dto;

import jakarta.validation.constraints.NotBlank;

public record ParticipantRequest(
        String fatherland,
        @NotBlank(message = "Фамилия обязательна")
        String surname,
        @NotBlank(message = "Имя обязательно")
        String name) {
}
