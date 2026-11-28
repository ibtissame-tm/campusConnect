package ma.ensam.campusconnect.entities;

import jakarta.persistence.*;
import lombok.*;
import ma.ensam.campusconnect.enums.TypeRoleClub;

import java.time.LocalDateTime;

/** Table role_club : rôle de gestion d'un utilisateur dans un club. */
@Entity
@Table(name = "role_club",
        uniqueConstraints = @UniqueConstraint(columnNames = {"utilisateur_id", "club_id", "role"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RoleClub {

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
    private TypeRoleClub role;

    @Column(name = "date_attribution")
    private LocalDateTime dateAttribution;

    @PrePersist
    public void prePersist() {
        if (dateAttribution == null) dateAttribution = LocalDateTime.now();
    }
}
