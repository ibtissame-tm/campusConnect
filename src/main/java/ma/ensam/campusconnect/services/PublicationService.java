package ma.ensam.campusconnect.services;

import ma.ensam.campusconnect.entities.Club;
import ma.ensam.campusconnect.entities.Publication;
import ma.ensam.campusconnect.entities.Utilisateur;
import ma.ensam.campusconnect.enums.RoleGlobal;
import ma.ensam.campusconnect.enums.TypePublication;
import ma.ensam.campusconnect.enums.TypeRoleClub;
import ma.ensam.campusconnect.enums.Visibilite;
import ma.ensam.campusconnect.repositories.PublicationRepository;
import ma.ensam.campusconnect.repositories.RoleClubRepository;
import ma.ensam.campusconnect.repositories.UtilisateurRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * F6 : publication de l'école par l'administrateur (sans club, toujours publique).
 * F9, F10, F11 : publier, modifier, supprimer et choisir la visibilité (responsable média).
 * Le type et la visibilité sont obligatoires à chaque publication (include du diagramme).
 */
@Service
public class PublicationService {

    /** La colonne TEXT contient 65 535 octets, soit au moins 16 000 caractères. */
    private static final int CONTENU_MAX = 10_000;

    private final PublicationRepository publicationRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final RoleClubRepository roleClubRepository;
    private final ClubService clubService;

    public PublicationService(PublicationRepository publicationRepository,
                              UtilisateurRepository utilisateurRepository,
                              RoleClubRepository roleClubRepository,
                              ClubService clubService) {
        this.publicationRepository = publicationRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.roleClubRepository = roleClubRepository;
        this.clubService = clubService;
    }

    @Transactional
    public Publication publier(String emailAuteur, Long clubId, String contenu, String imageUrl,
                               TypePublication type, Visibilite visibilite) {
        Utilisateur auteur = utilisateur(emailAuteur);
        Publication p = new Publication();
        p.setAuteur(auteur);
        p.setContenu(contenuObligatoire(contenu));
        p.setImageUrl(Affichage.url(imageUrl, "Image"));
        p.setType(typeObligatoire(type));

        if (clubId == null) {
            // Publication de l'école : réservée à l'administrateur, toujours publique.
            if (auteur.getRoleGlobal() != RoleGlobal.ADMIN) {
                throw new AccessDeniedException("Réservé à l'administrateur principal.");
            }
            p.setVisibilite(Visibilite.PUBLIQUE);
        } else {
            Club club = clubService.trouverParId(clubId);
            verifierResponsableMedia(auteur, club);
            p.setClub(club);
            p.setVisibilite(visibiliteObligatoire(visibilite));
        }
        return publicationRepository.save(p);
    }

    @Transactional
    public Publication modifier(Long id, String emailDemandeur, String contenu, String imageUrl,
                                TypePublication type, Visibilite visibilite) {
        Publication p = trouverParId(id);
        verifierDroitDeGestion(utilisateur(emailDemandeur), p);
        p.setContenu(contenuObligatoire(contenu));
        p.setImageUrl(Affichage.url(imageUrl, "Image"));
        p.setType(typeObligatoire(type));
        p.setVisibilite(p.estAnnonce() ? Visibilite.PUBLIQUE : visibiliteObligatoire(visibilite));
        return publicationRepository.save(p);
    }

    @Transactional
    public void supprimer(Long id, String emailDemandeur) {
        Publication p = trouverParId(id);
        verifierDroitDeGestion(utilisateur(emailDemandeur), p);
        publicationRepository.delete(p);
    }

    public Publication trouverParId(Long id) {
        return publicationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Publication introuvable."));
    }

    private Utilisateur utilisateur(String email) {
        return utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable."));
    }

    private void verifierResponsableMedia(Utilisateur u, Club club) {
        if (!roleClubRepository.existsByUtilisateurIdAndClubIdAndRole(
                u.getId(), club.getId(), TypeRoleClub.RESPONSABLE_MEDIA)) {
            throw new AccessDeniedException("Vous n'êtes pas responsable média de ce club.");
        }
        if (!club.isActif()) {
            throw new IllegalArgumentException("Ce club est désactivé.");
        }
    }

    /** Publication de l'école → administrateur ; publication de club → responsable média du club. */
    private void verifierDroitDeGestion(Utilisateur u, Publication p) {
        if (p.estAnnonce()) {
            if (u.getRoleGlobal() != RoleGlobal.ADMIN) {
                throw new AccessDeniedException("Réservé à l'administrateur principal.");
            }
        } else {
            verifierResponsableMedia(u, p.getClub());
        }
    }

    private String contenuObligatoire(String contenu) {
        if (contenu == null || contenu.isBlank()) {
            throw new IllegalArgumentException("Le contenu de la publication est obligatoire.");
        }
        return Affichage.texteLong(contenu, CONTENU_MAX, "Contenu");
    }

    private TypePublication typeObligatoire(TypePublication type) {
        if (type == null) throw new IllegalArgumentException("Choisissez le type de publication.");
        return type;
    }

    private Visibilite visibiliteObligatoire(Visibilite v) {
        if (v == null) throw new IllegalArgumentException("Choisissez la visibilité de la publication.");
        return v;
    }
}
