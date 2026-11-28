package ma.ensam.campusconnect.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/** Table abonnement : un étudiant suit-il le club ? */
@Entity
@Table(name = "abonnement",
        uniqueConstraints = @UniqueConstraint(columnNames = {"utilisateur_id", "club_id"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Abonnement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Utilisateur utilisateur;

    @ManyToOne
    @JoinColumn(name = "club_id", nullable = false)
    private Club club;

    @Column(name = "date_abonnement")
    private LocalDateTime dateAbonnement;

    @PrePersist
    public void prePersist() {
        if (dateAbonnement == null) dateAbonnement = LocalDateTime.now();
    }
}
