package ma.ensam.campusconnect.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.ColumnDefault;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Table club (livrable 2, section 7). */
@Entity
@Table(name = "club")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Club {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 150)
    private String nom;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "logo_url", length = 255)
    private String logoUrl;

    @Column(name = "couverture_url", length = 255)
    private String couvertureUrl;

    @ColumnDefault("true")
    private boolean actif = true;

    @Column(name = "date_creation")
    private LocalDateTime dateCreation;

    @OneToMany(mappedBy = "club")
    private List<Publication> publications = new ArrayList<>();

    @OneToMany(mappedBy = "club")
    private List<Adhesion> adhesions = new ArrayList<>();

    @OneToMany(mappedBy = "club")
    private List<Abonnement> abonnements = new ArrayList<>();

    @OneToMany(mappedBy = "club")
    private List<RoleClub> rolesClub = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        if (dateCreation == null) dateCreation = LocalDateTime.now();
    }
}
