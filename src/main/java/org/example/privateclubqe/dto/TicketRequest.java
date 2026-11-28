package org.example.privateclubqe.dto;

import jakarta.validation.constraints.NotNull;

public record TicketRequest(@NotNull Long participantId) {}