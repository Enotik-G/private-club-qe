package org.example.privateclubqe.model;
import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;


@Entity
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class Participants {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String name;
    @Column(nullable = false, length = 255)
    private String surname;
    @Column(nullable = false, length = 255)
    private String fatherland;

    @OneToMany(mappedBy = "participants")
    private List<Tickets> tickets = new ArrayList<>();
}

