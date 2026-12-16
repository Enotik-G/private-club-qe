package org.example.privateclubqe.dto;

import java.util.UUID;

public record TicketResponse(Long id, Long participantId, UUID qrToken) {
}