package ma.ensam.campusconnect.services;

import ma.ensam.campusconnect.entities.Club;
import ma.ensam.campusconnect.entities.Utilisateur;
import ma.ensam.campusconnect.enums.TypeRoleClub;
import ma.ensam.campusconnect.repositories.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * F3 : créer, modifier et supprimer un club (administrateur principal).
 * F8 : modifier la page du club (description, logo, couverture) (responsable média).
 */
@Service
public class ClubService {

    private static final int DESCRIPTION_MAX = 5_000;

    private final ClubRepository clubRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final RoleClubRepository roleClubRepository;
    private final AdhesionRepository adhesionRepository;
    private final AbonnementRepository abonnementRepository;
    private final PublicationRepository publicationRepository;

    public ClubService(ClubRepository clubRepository,
                       UtilisateurRepository utilisateurRepository,
                       RoleClubRepository roleClubRepository,
                       AdhesionRepository adhesionRepository,
                       AbonnementRepository abonnementRepository,
                       PublicationRepository publicationRepository) {
        this.clubRepository = clubRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.roleClubRepository = roleClubRepository;
        this.adhesionRepository = adhesionRepository;
        this.abonnementRepository = abonnementRepository;
        this.publicationRepository = publicationRepository;
    }

    public Club trouverParId(Long id) {
        return clubRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Club introuvable."));
    }

    @Transactional
    public Club creerClub(String nom, String description, String logoUrl, String couvertureUrl) {
        String nomPropre = nomObligatoire(nom);
        if (clubRepository.existsByNom(nomPropre)) {
            throw new IllegalArgumentException("Un club avec ce nom existe déjà.");
        }
        Club club = new Club();
        club.setNom(nomPropre);
        remplirPage(club, description, logoUrl, couvertureUrl);
        club.setActif(true);
        return clubRepository.save(club);
    }

    /** Modification complète par l'administrateur (nom compris). */
    @Transactional
    public Club modifierClub(Long id, String nom, String description,
                             String logoUrl, String couvertureUrl) {
        Club club = trouverParId(id);
        String nomPropre = nomObligatoire(nom);
        if (clubRepository.existsByNomAndIdNot(nomPropre, id)) {
            throw new IllegalArgumentException("Un club avec ce nom existe déjà.");
        }
        club.setNom(nomPropre);
        remplirPage(club, description, logoUrl, couvertureUrl);
        return clubRepository.save(club);
    }

    /** F8 : le responsable média modifie la page de son club (pas le nom). */
    @Transactional
    public Club modifierPageClub(Long id, String emailResponsable, String description,
                                 String logoUrl, String couvertureUrl) {
        Utilisateur u = utilisateurRepository.findByEmail(emailResponsable)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable."));
        if (!roleClubRepository.existsByUtilisateurIdAndClubIdAndRole(
                u.getId(), id, TypeRoleClub.RESPONSABLE_MEDIA)) {
            throw new AccessDeniedException("Vous n'êtes pas responsable média de ce club.");
        }
        Club club = trouverParId(id);
        if (!club.isActif()) {
            throw new IllegalArgumentException("Ce club est désactivé.");
        }
        remplirPage(club, description, logoUrl, couvertureUrl);
        return clubRepository.save(club);
    }

    /** Active / désactive un club (colonne actif) : un club inactif n'est plus visible des étudiants. */
    @Transactional
    public Club changerActif(Long id) {
        Club club = trouverParId(id);
        club.setActif(!club.isActif());
        return clubRepository.save(club);
    }

    /** Suppression : on retire d'abord les lignes qui référencent le club (clés étrangères). */
    @Transactional
    public void supprimerClub(Long id) {
        Club club = trouverParId(id);
        publicationRepository.deleteByClubId(id);
        abonnementRepository.deleteByClubId(id);
        adhesionRepository.deleteByClubId(id);
        roleClubRepository.deleteByClubId(id);
        clubRepository.delete(club);
    }

    private String nomObligatoire(String nom) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom du club est obligatoire.");
        }
        return Affichage.limiter(nom.trim(), 150, "Nom du club");
    }

    /** Champs de la page d'un club, communs à l'administrateur et au responsable média. */
    private void remplirPage(Club club, String description, String logoUrl, String couvertureUrl) {
        club.setDescription(Affichage.texteLong(description, DESCRIPTION_MAX, "Description"));
        club.setLogoUrl(Affichage.url(logoUrl, "Logo"));
        club.setCouvertureUrl(Affichage.url(couvertureUrl, "Image de couverture"));
    }
}
