package ma.ensam.campusconnect.entities;

import jakarta.persistence.*;
import lombok.*;
import ma.ensam.campusconnect.enums.TypePublication;
import ma.ensam.campusconnect.enums.Visibilite;
import org.hibernate.annotations.ColumnDefault;

import java.time.LocalDateTime;

/**
 * Table publication (livrable 2, section 7).
 * club_id vide = publication de l'école (annonce ou compétition), toujours publique.
 */
@Entity
@Table(name = "publication")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Publication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "club_id")
    private Club club;

    @ManyToOne
    @JoinColumn(name = "auteur_id", nullable = false)
    private Utilisateur auteur;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String contenu;

    @Column(name = "image_url", length = 255)
    private String imageUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Visibilite visibilite;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @ColumnDefault("'ACTUALITE'")
    private TypePublication type = TypePublication.ACTUALITE;

    @Column(name = "date_creation")
    private LocalDateTime dateCreation;

    @Column(name = "date_modification")
    private LocalDateTime dateModification;

    /** Une publication sans club est une publication de l'école (diagramme de classes). */
    public boolean estAnnonce() {
        return club == null;
    }

    @PrePersist
    public void prePersist() {
        if (dateCreation == null) dateCreation = LocalDateTime.now();
        dateModification = dateCreation;
    }

    @PreUpdate
    public void preUpdate() {
        dateModification = LocalDateTime.now();
    }
}
