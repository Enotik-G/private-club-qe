package org.example.privateclubqe.dto;

import java.time.Instant;
import java.util.UUID;

public record TicketResponse(UUID id, Long participantId, Instant usedAt) {}