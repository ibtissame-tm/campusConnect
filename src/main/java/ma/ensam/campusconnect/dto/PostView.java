package ma.ensam.campusconnect.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * Données d'affichage d'une publication.
 * Le livrable ne prévoit pas de colonne « titre » : la première ligne du contenu
 * sert de titre à l'affichage (titre), le reste est le texte (texte).
 */
@Getter
@Setter
public class PostView {
    private Long id;
    private String titre;              // 1re ligne du contenu (affichage uniquement)
    private String texte;              // contenu sans la 1re ligne
    private String contenu;            // contenu complet (formulaires de modification)
    private String type;               // ACTUALITE | COMPETITION
    private String visibilite;         // PUBLIQUE | PRIVEE
    private String datePublication;    // texte : "Il y a 2 h"
    private boolean modifiee;
    private String imageUrl;
    private String auteur;
    private ClubView club;
}
