package org.example.privateclubqe.mapper;

import org.example.privateclubqe.dto.TicketResponse;
import org.example.privateclubqe.model.Ticket;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TicketMapper {
    @Mapping(source = "participant.id", target = "participantId")
    TicketResponse toResponse(Ticket ticket);

    List<TicketResponse> toListResponse(List<Ticket> tickets);
}
