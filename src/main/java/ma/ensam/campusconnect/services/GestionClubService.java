package ma.ensam.campusconnect.services;

import ma.ensam.campusconnect.dto.AbonneView;
import ma.ensam.campusconnect.dto.AdhesionView;
import ma.ensam.campusconnect.dto.ClubView;
import ma.ensam.campusconnect.dto.StudentView;
import ma.ensam.campusconnect.entities.Adhesion;
import ma.ensam.campusconnect.entities.Club;
import ma.ensam.campusconnect.entities.RoleClub;
import ma.ensam.campusconnect.entities.Utilisateur;
import ma.ensam.campusconnect.enums.RoleGlobal;
import ma.ensam.campusconnect.enums.StatutAdhesion;
import ma.ensam.campusconnect.enums.TypeRoleClub;
import ma.ensam.campusconnect.repositories.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Données de l'espace responsable (responsable média / responsable adhésion). */
@Service
public class GestionClubService {

    private final UtilisateurRepository utilisateurRepository;
    private final RoleClubRepository roleClubRepository;
    private final AdhesionRepository adhesionRepository;
    private final AbonnementRepository abonnementRepository;
    private final PublicationRepository publicationRepository;

    public GestionClubService(UtilisateurRepository utilisateurRepository,
                              RoleClubRepository roleClubRepository,
                              AdhesionRepository adhesionRepository,
                              AbonnementRepository abonnementRepository,
                              PublicationRepository publicationRepository) {
        this.utilisateurRepository = utilisateurRepository;
        this.roleClubRepository = roleClubRepository;
        this.adhesionRepository = adhesionRepository;
        this.abonnementRepository = abonnementRepository;
        this.publicationRepository = publicationRepository;
    }

    private Utilisateur utilisateur(String email) {
        return utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable."));
    }

    /** Clubs actifs que l'utilisateur gère (au moins un rôle), triés par nom. */
    @Transactional(readOnly = true)
    public List<ClubView> clubsGeres(String email) {
        Utilisateur u = utilisateur(email);
        return roleClubRepository.findByUtilisateurId(u.getId()).stream()
                .map(RoleClub::getClub)
                .filter(Club::isActif)
                .collect(Collectors.toMap(Club::getId, c -> c, (a, b) -> a))
                .values().stream()
                .sorted(Comparator.comparing(Club::getNom, String.CASE_INSENSITIVE_ORDER))
                .map(ClubView::leger)
                .toList();
    }

    /** Rôles de l'utilisateur dans ce club ; refus si aucun. */
    @Transactional(readOnly = true)
    public Set<TypeRoleClub> roles(String email, Long clubId) {
        Utilisateur u = utilisateur(email);
        Set<TypeRoleClub> roles = roleClubRepository.findByUtilisateurIdAndClubId(u.getId(), clubId).stream()
                .map(RoleClub::getRole)
                .collect(Collectors.toSet());
        if (roles.isEmpty()) {
            throw new AccessDeniedException("Vous n'êtes pas responsable de ce club.");
        }
        return roles;
    }

    @Transactional(readOnly = true)
    public ClubView club(Long clubId, ClubView base) {
        base.setFollowersCount(abonnementRepository.countByClubId(clubId));
        base.setMembersCount(adhesionRepository.countByClubIdAndStatut(clubId, StatutAdhesion.ACTIVE));
        base.setPendingCount(adhesionRepository.countByClubIdAndStatut(clubId, StatutAdhesion.EN_ATTENTE));
        base.setPostsCount(publicationRepository.countByClubId(clubId));
        return base;
    }

    /** F17 : demandes EN_ATTENTE, de la plus ancienne à la plus récente. */
    @Transactional(readOnly = true)
    public List<AdhesionView> demandes(Long clubId) {
        List<RoleClub> roles = roleClubRepository.findByClubId(clubId);
        return adhesionRepository.findByClubIdAndStatutOrderByDateAdhesionAsc(clubId, StatutAdhesion.EN_ATTENTE)
                .stream().map(a -> vue(a, roles)).toList();
    }

    /** F16 : membres du club (actifs puis inactifs). */
    @Transactional(readOnly = true)
    public List<AdhesionView> membres(Long clubId) {
        List<RoleClub> roles = roleClubRepository.findByClubId(clubId);
        return adhesionRepository.findByClubIdOrderByDateAdhesionDesc(clubId).stream()
                .filter(a -> a.getStatut() != StatutAdhesion.EN_ATTENTE)
                .sorted(Comparator.comparing((Adhesion a) -> a.getStatut() != StatutAdhesion.ACTIVE))
                .map(a -> vue(a, roles))
                .toList();
    }

    /** F15 : étudiants actifs qui ne sont pas encore membres actifs du club. */
    @Transactional(readOnly = true)
    public List<StudentView> etudiantsAjoutables(Long clubId) {
        Set<Long> actifs = adhesionRepository.findByClubIdAndStatutOrderByDateAdhesionAsc(clubId, StatutAdhesion.ACTIVE)
                .stream().map(a -> a.getUtilisateur().getId()).collect(Collectors.toSet());
        return utilisateurRepository.findByRoleGlobalOrderByNomAscPrenomAsc(RoleGlobal.ETUDIANT).stream()
                .filter(Utilisateur::isActif)
                .filter(u -> !actifs.contains(u.getId()))
                .map(StudentView::new)
                .toList();
    }

    /** F13 : abonnés du club. */
    @Transactional(readOnly = true)
    public List<AbonneView> abonnes(Long clubId) {
        return abonnementRepository.findByClubIdOrderByDateAbonnementDesc(clubId).stream()
                .map(a -> {
                    StudentView s = new StudentView(a.getUtilisateur());
                    return new AbonneView(s.getNomComplet(), s.getInitiales(), s.getEmail(),
                            Affichage.date(a.getDateAbonnement()));
                })
                .toList();
    }

    private AdhesionView vue(Adhesion a, List<RoleClub> rolesClub) {
        StudentView s = new StudentView(a.getUtilisateur());
        List<String> roles = rolesClub.stream()
                .filter(r -> r.getUtilisateur().getId().equals(a.getUtilisateur().getId()))
                .map(r -> r.getRole().name())
                .distinct()
                .toList();
        return new AdhesionView(a.getId(), s.getNomComplet(), s.getInitiales(), s.getEmail(),
                a.getStatut().name(), roles, Affichage.dateRelative(a.getDateAdhesion()));
    }
}
