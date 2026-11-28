package org.example.privateclubqe.model;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;


@Entity
@Table(name = "tickets")
@Getter
@Setter
@NoArgsConstructor
public class Tickets{
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "participant_id", nullable = false)
    private Participant participants;

    @Column(name = "used_at")
    private Instant usedAt;

    public Tickets(Participant participants) {
        this.participants = participants;
    }
}
