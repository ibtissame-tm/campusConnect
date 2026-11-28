package ma.ensam.campusconnect.entities;

import jakarta.persistence.*;
import lombok.*;
import ma.ensam.campusconnect.enums.RoleGlobal;
import org.hibernate.annotations.ColumnDefault;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Table utilisateur (livrable 2, section 7). */
@Entity
@Table(name = "utilisateur")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String prenom;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    /** Haché avec BCrypt. */
    @Column(name = "mot_de_passe", nullable = false, length = 255)
    private String motDePasse;

    @Column(name = "photo_url", length = 255)
    private String photoUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "role_global", nullable = false)
    private RoleGlobal roleGlobal;

    @ColumnDefault("true")
    private boolean actif = true;

    @Column(name = "date_creation")
    private LocalDateTime dateCreation;

    @OneToMany(mappedBy = "auteur")
    private List<Publication> publications = new ArrayList<>();

    @OneToMany(mappedBy = "utilisateur")
    private List<Adhesion> adhesions = new ArrayList<>();

    @OneToMany(mappedBy = "utilisateur")
    private List<Abonnement> abonnements = new ArrayList<>();

    @OneToMany(mappedBy = "utilisateur")
    private List<RoleClub> rolesClub = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        if (dateCreation == null) dateCreation = LocalDateTime.now();
    }
}
