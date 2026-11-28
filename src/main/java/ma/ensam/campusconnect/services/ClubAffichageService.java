package ma.ensam.campusconnect.services;

import ma.ensam.campusconnect.dto.ClubView;
import ma.ensam.campusconnect.dto.StudentView;
import ma.ensam.campusconnect.entities.Adhesion;
import ma.ensam.campusconnect.entities.Club;
import ma.ensam.campusconnect.entities.RoleClub;
import ma.ensam.campusconnect.entities.Utilisateur;
import ma.ensam.campusconnect.enums.StatutAdhesion;
import ma.ensam.campusconnect.repositories.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/** F7 : liste des clubs et page d'un club. */
@Service
public class ClubAffichageService {

    private final ClubRepository clubRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final AbonnementRepository abonnementRepository;
    private final AdhesionRepository adhesionRepository;
    private final RoleClubRepository roleClubRepository;
    private final PublicationRepository publicationRepository;

    public ClubAffichageService(ClubRepository clubRepository,
                                UtilisateurRepository utilisateurRepository,
                                AbonnementRepository abonnementRepository,
                                AdhesionRepository adhesionRepository,
                                RoleClubRepository roleClubRepository,
                                PublicationRepository publicationRepository) {
        this.clubRepository = clubRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.abonnementRepository = abonnementRepository;
        this.adhesionRepository = adhesionRepository;
        this.roleClubRepository = roleClubRepository;
        this.publicationRepository = publicationRepository;
    }

    private Utilisateur utilisateur(String email) {
        return utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable."));
    }

    @Transactional(readOnly = true)
    public List<ClubView> lister(String email, String q, String filter, String sort) {
        Utilisateur u = utilisateur(email);
        String recherche = q == null ? "" : q.trim().toLowerCase();

        List<ClubView> resultat = clubRepository.findByActifTrueOrderByNomAsc().stream()
                .filter(c -> recherche.isEmpty() || c.getNom().toLowerCase().contains(recherche)
                        || (c.getDescription() != null && c.getDescription().toLowerCase().contains(recherche)))
                .map(c -> avecCompteurs(c, u))
                .filter(v -> switch (filter) {
                    case "following" -> v.isFollowedByMe();
                    case "member" -> "ACTIVE".equals(v.getMembershipStatus());
                    default -> true;
                })
                .collect(Collectors.toCollection(ArrayList::new));

        if (!"name".equals(sort)) {
            resultat.sort(Comparator.comparingLong(ClubView::getFollowersCount).reversed());
        }
        return resultat;
    }

    @Transactional(readOnly = true)
    public ClubView detail(String email, Long clubId) {
        Utilisateur u = utilisateur(email);
        Club club = clubRepository.findById(clubId)
                .filter(Club::isActif)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Club introuvable"));

        ClubView vue = avecCompteurs(club, u);
        List<RoleClub> roles = roleClubRepository.findByClubId(clubId);

        // Membres actifs, avec leurs éventuels rôles (les responsables sont membres actifs).
        for (Adhesion a : adhesionRepository.findByClubIdAndStatutOrderByDateAdhesionAsc(clubId, StatutAdhesion.ACTIVE)) {
            Utilisateur m = a.getUtilisateur();
            List<String> rolesMembre = roles.stream()
                    .filter(r -> r.getUtilisateur().getId().equals(m.getId()))
                    .map(r -> r.getRole().name())
                    .distinct()
                    .toList();
            vue.getMembres().add(new StudentView(m, rolesMembre));
        }
        // Responsables d'abord.
        vue.getMembres().sort(Comparator.comparing((StudentView s) -> s.getRoles().isEmpty()));
        return vue;
    }

    /** Page de présentation publique : quelques clubs actifs, les plus suivis. */
    @Transactional(readOnly = true)
    public List<ClubView> vitrine() {
        return clubRepository.findByActifTrueOrderByNomAsc().stream()
                .map(c -> {
                    ClubView v = ClubView.leger(c);
                    v.setFollowersCount(abonnementRepository.countByClubId(c.getId()));
                    return v;
                })
                .sorted(Comparator.comparingLong(ClubView::getFollowersCount).reversed())
                .limit(6)
                .toList();
    }

    private ClubView avecCompteurs(Club c, Utilisateur u) {
        ClubView v = ClubView.leger(c);
        v.setFollowersCount(abonnementRepository.countByClubId(c.getId()));
        v.setMembersCount(adhesionRepository.countByClubIdAndStatut(c.getId(), StatutAdhesion.ACTIVE));
        v.setPostsCount(publicationRepository.countByClubId(c.getId()));
        v.setFollowedByMe(abonnementRepository.existsByUtilisateurIdAndClubId(u.getId(), c.getId()));
        v.setMembershipStatus(adhesionRepository.findByUtilisateurIdAndClubId(u.getId(), c.getId())
                .map(a -> a.getStatut().name())
                .orElse(null));
        return v;
    }
}
