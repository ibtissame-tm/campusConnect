package ma.ensam.campusconnect.services;

import ma.ensam.campusconnect.dto.ProfileView;
import ma.ensam.campusconnect.dto.StudentView;
import ma.ensam.campusconnect.entities.Utilisateur;
import ma.ensam.campusconnect.enums.StatutAdhesion;
import ma.ensam.campusconnect.repositories.AbonnementRepository;
import ma.ensam.campusconnect.repositories.AdhesionRepository;
import ma.ensam.campusconnect.repositories.RoleClubRepository;
import ma.ensam.campusconnect.repositories.UtilisateurRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Consultation et mise à jour du profil (F2). */
@Service
public class ProfilService {

    private final UtilisateurRepository utilisateurRepository;
    private final AbonnementRepository abonnementRepository;
    private final AdhesionRepository adhesionRepository;
    private final RoleClubRepository roleClubRepository;
    private final PasswordEncoder passwordEncoder;

    public ProfilService(UtilisateurRepository utilisateurRepository,
                         AbonnementRepository abonnementRepository,
                         AdhesionRepository adhesionRepository,
                         RoleClubRepository roleClubRepository,
                         PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.abonnementRepository = abonnementRepository;
        this.adhesionRepository = adhesionRepository;
        this.roleClubRepository = roleClubRepository;
        this.passwordEncoder = passwordEncoder;
    }

    private Utilisateur utilisateur(String email) {
        return utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable."));
    }

    @Transactional(readOnly = true)
    public ProfileView profil(String email) {
        Utilisateur u = utilisateur(email);
        StudentView s = new StudentView(u);

        ProfileView p = new ProfileView();
        p.setPrenom(s.getPrenom());
        p.setNom(s.getNom());
        p.setInitiales(s.getInitiales());
        p.setEmail(u.getEmail());
        p.setPhotoUrl(s.getPhotoUrl());
        p.setRoleGlobal(u.getRoleGlobal().name());
        // Comme les listes affichées, les compteurs ignorent les clubs désactivés.
        p.setFollowingCount(abonnementRepository.findByUtilisateurId(u.getId()).stream()
                .filter(a -> a.getClub().isActif())
                .count());
        p.setMembershipCount(adhesionRepository.findByUtilisateurId(u.getId()).stream()
                .filter(a -> a.getStatut() == StatutAdhesion.ACTIVE && a.getClub().isActif())
                .count());
        return p;
    }

    /** Ex. : "Responsable média · AI & Data Club". Liste vide si aucun rôle. */
    @Transactional(readOnly = true)
    public List<String> rolesLabels(String email) {
        Utilisateur u = utilisateur(email);
        return roleClubRepository.findByUtilisateurId(u.getId()).stream()
                .map(r -> Affichage.libelleRole(r.getRole()) + " · " + r.getClub().getNom())
                .toList();
    }

    @Transactional
    public void modifierProfil(String email, String prenom, String nom, String photoUrl) {
        if (prenom == null || prenom.isBlank() || nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le prénom et le nom sont obligatoires.");
        }
        Utilisateur u = utilisateur(email);
        u.setPrenom(Affichage.limiter(prenom.trim(), 100, "Prénom"));
        u.setNom(Affichage.limiter(nom.trim(), 100, "Nom"));
        u.setPhotoUrl(Affichage.url(photoUrl, "Photo"));
        utilisateurRepository.save(u);
    }

    @Transactional
    public void changerMotDePasse(String email, String actuel, String nouveau, String confirmation) {
        UtilisateurService.verifierMotDePasse(nouveau, "Le nouveau mot de passe");
        if (!nouveau.equals(confirmation)) {
            throw new IllegalArgumentException("La confirmation ne correspond pas au nouveau mot de passe.");
        }
        Utilisateur u = utilisateur(email);
        if (actuel == null || !passwordEncoder.matches(actuel, u.getMotDePasse())) {
            throw new IllegalArgumentException("Le mot de passe actuel est incorrect.");
        }
        u.setMotDePasse(passwordEncoder.encode(nouveau));
        utilisateurRepository.save(u);
    }
}
