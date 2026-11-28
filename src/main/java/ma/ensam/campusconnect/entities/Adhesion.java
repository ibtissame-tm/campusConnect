package ma.ensam.campusconnect.entities;

import jakarta.persistence.*;
import lombok.*;
import ma.ensam.campusconnect.enums.StatutAdhesion;

import java.time.LocalDateTime;

/** Table adhesion : un étudiant est-il membre du club ? */
@Entity
@Table(name = "adhesion",
        uniqueConstraints = @UniqueConstraint(columnNames = {"utilisateur_id", "club_id"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Adhesion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Utilisateur utilisateur;

    @ManyToOne
    @JoinColumn(name = "club_id", nullable = false)
    private Club club;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutAdhesion statut;

    @Column(name = "date_adhesion")
    private LocalDateTime dateAdhesion;

    @PrePersist
    public void prePersist() {
        if (dateAdhesion == null) dateAdhesion = LocalDateTime.now();
    }
}
