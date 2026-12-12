package org.example.privateclubqe.mapper;

import org.example.privateclubqe.dto.ParticipantResponse;
import org.example.privateclubqe.dto.TicketResponse;
import org.example.privateclubqe.model.Participant;
import org.example.privateclubqe.model.Ticket;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ParticipantMapper {
    ParticipantResponse toResponse(Participant participant);

    List<ParticipantResponse> toListResponse(List<Participant> participants);

    @Mapping(source = "participant.id", target = "participantId")
    TicketResponse toResponse(Ticket ticket);

}
