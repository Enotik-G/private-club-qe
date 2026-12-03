package org.example.privateclubqe.model;
import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
@Table(name = "participants")
public class Participant {

    public Participant(String fatherland, String surname, String name) {
        this.fatherland = fatherland;
        this.name = name;
        this.surname = surname;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String name;
    @Column(nullable = false, length = 255)
    private String surname;
    @Column(length = 255)
    private String fatherland;

    @OneToMany(mappedBy = "participants", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<Tickets> tickets = new ArrayList<>();
}




