package ma.ensam.campusconnect.services;

import ma.ensam.campusconnect.dto.ActiviteView;
import ma.ensam.campusconnect.dto.ClubView;
import ma.ensam.campusconnect.dto.RoleView;
import ma.ensam.campusconnect.dto.StudentRowView;
import ma.ensam.campusconnect.dto.StudentView;
import ma.ensam.campusconnect.entities.Club;
import ma.ensam.campusconnect.entities.Publication;
import ma.ensam.campusconnect.entities.Utilisateur;
import ma.ensam.campusconnect.enums.RoleGlobal;
import ma.ensam.campusconnect.enums.StatutAdhesion;
import ma.ensam.campusconnect.repositories.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Données du tableau de bord de l'administrateur principal. */
@Service
public class AdminService {

    private final UtilisateurRepository utilisateurRepository;
    private final ClubRepository clubRepository;
    private final PublicationRepository publicationRepository;
    private final AbonnementRepository abonnementRepository;
    private final AdhesionRepository adhesionRepository;
    private final RoleClubRepository roleClubRepository;

    public AdminService(UtilisateurRepository utilisateurRepository,
                        ClubRepository clubRepository,
                        PublicationRepository publicationRepository,
                        AbonnementRepository abonnementRepository,
                        AdhesionRepository adhesionRepository,
                        RoleClubRepository roleClubRepository) {
        this.utilisateurRepository = utilisateurRepository;
        this.clubRepository = clubRepository;
        this.publicationRepository = publicationRepository;
        this.abonnementRepository = abonnementRepository;
        this.adhesionRepository = adhesionRepository;
        this.roleClubRepository = roleClubRepository;
    }

    @Transactional(readOnly = true)
    public Map<String, Long> stats() {
        return Map.of(
                "studentsCount", utilisateurRepository.countByRoleGlobal(RoleGlobal.ETUDIANT),
                "clubsCount", clubRepository.count(),
                "postsCount", publicationRepository.count(),
                "rolesCount", roleClubRepository.count());
    }

    /** Nombre de publications sur les 7 derniers jours (graphique). */
    @Transactional(readOnly = true)
    public List<ActiviteView> activite() {
        LocalDate aujourdHui = LocalDate.now();
        List<Publication> publications = publicationRepository.findAll();

        List<LocalDate> jours = new ArrayList<>();
        for (int i = 6; i >= 0; i--) jours.add(aujourdHui.minusDays(i));

        List<Long> comptes = jours.stream()
                .map(j -> publications.stream()
                        .filter(p -> p.getDateCreation() != null && p.getDateCreation().toLocalDate().equals(j))
                        .count())
                .toList();
        long max = comptes.stream().mapToLong(Long::longValue).max().orElse(0);

        List<ActiviteView> resultat = new ArrayList<>();
        for (int i = 0; i < jours.size(); i++) {
            long c = comptes.get(i);
            int pourcent = max == 0 ? 3 : (int) Math.max(8, c * 100 / max);
            resultat.add(new ActiviteView(libelleJour(jours.get(i)), c, pourcent));
        }
        return resultat;
    }

    @Transactional(readOnly = true)
    public List<ClubView> clubs() {
        return clubRepository.findAllByOrderByNomAsc().stream()
                .map(c -> {
                    ClubView v = ClubView.leger(c);
                    v.setFollowersCount(abonnementRepository.countByClubId(c.getId()));
                    v.setMembersCount(adhesionRepository.countByClubIdAndStatut(c.getId(), StatutAdhesion.ACTIVE));
                    v.setPostsCount(publicationRepository.countByClubId(c.getId()));
                    return v;
                })
                .toList();
    }

    /** Tous les comptes (F4), filtrés par nom ou e-mail. */
    @Transactional(readOnly = true)
    public List<StudentRowView> comptes(String q) {
        String recherche = q == null ? "" : q.trim().toLowerCase();
        List<StudentRowView> resultat = new ArrayList<>();
        for (Utilisateur u : utilisateurRepository.findAllByOrderByRoleGlobalAscNomAscPrenomAsc()) {
            StudentView s = new StudentView(u);
            boolean correspond = recherche.isEmpty()
                    || s.getNomComplet().toLowerCase().contains(recherche)
                    || s.getEmail().toLowerCase().contains(recherche);
            if (!correspond) continue;
            long clubsCount = adhesionRepository.findByUtilisateurId(u.getId()).stream()
                    .filter(a -> a.getStatut() == StatutAdhesion.ACTIVE)
                    .count();
            resultat.add(new StudentRowView(u.getId(), s.getNomComplet(), s.getInitiales(), s.getEmail(),
                    u.getRoleGlobal().name(), u.isActif(), clubsCount));
        }
        return resultat;
    }

    /** Étudiants actifs (listes déroulantes d'attribution de rôle). */
    @Transactional(readOnly = true)
    public List<StudentView> etudiants() {
        return utilisateurRepository.findByRoleGlobalOrderByNomAscPrenomAsc(RoleGlobal.ETUDIANT).stream()
                .filter(Utilisateur::isActif)
                .map(StudentView::new)
                .toList();
    }

    /** Rôles attribués (F5). */
    @Transactional(readOnly = true)
    public List<RoleView> roles() {
        return roleClubRepository.findAllByOrderByClubNomAscRoleAsc().stream()
                .map(r -> {
                    StudentView s = new StudentView(r.getUtilisateur());
                    return new RoleView(r.getId(), s.getNomComplet(), s.getInitiales(), s.getEmail(),
                            r.getClub().getNom(), r.getRole().name(), Affichage.date(r.getDateAttribution()));
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Club> clubsPourListe() {
        return clubRepository.findAllByOrderByNomAsc();
    }

    private String libelleJour(LocalDate d) {
        String l = d.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.FRENCH).replace(".", "");
        return l.isEmpty() ? "" : Character.toUpperCase(l.charAt(0)) + l.substring(1);
    }
}
