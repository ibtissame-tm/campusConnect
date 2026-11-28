package ma.ensam.campusconnect.services;

import ma.ensam.campusconnect.entities.Utilisateur;
import ma.ensam.campusconnect.enums.RoleGlobal;
import ma.ensam.campusconnect.repositories.UtilisateurRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

/** Comptes utilisateurs (F4 : créés uniquement par l'administrateur principal). */
@Service
public class UtilisateurService {

    private static final Pattern FORMAT_EMAIL = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");

    /** BCrypt ne prend pas en compte plus de 72 octets. */
    private static final int MOT_DE_PASSE_MAX_OCTETS = 72;

    /** Règles communes à la création d'un compte et au changement de mot de passe. */
    static void verifierMotDePasse(String motDePasse, String libelle) {
        if (motDePasse == null || motDePasse.length() < 8) {
            throw new IllegalArgumentException(libelle + " doit contenir au moins 8 caractères.");
        }
        if (motDePasse.getBytes(StandardCharsets.UTF_8).length > MOT_DE_PASSE_MAX_OCTETS) {
            throw new IllegalArgumentException(libelle
                    + " est trop long : 72 caractères au maximum (les lettres accentuées comptent double).");
        }
    }

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    public UtilisateurService(UtilisateurRepository utilisateurRepository,
                              PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Utilisateur creerUtilisateur(String prenom, String nom, String email,
                                        String motDePasse, RoleGlobal role) {
        if (prenom == null || prenom.isBlank() || nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le prénom et le nom sont obligatoires.");
        }
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("L'adresse e-mail est obligatoire.");
        }
        String emailPropre = Affichage.limiter(email.trim().toLowerCase(), 150, "E-mail");
        if (!FORMAT_EMAIL.matcher(emailPropre).matches()) {
            throw new IllegalArgumentException("L'adresse e-mail n'est pas valide.");
        }
        if (utilisateurRepository.existsByEmail(emailPropre)) {
            throw new IllegalArgumentException("Cet e-mail est déjà utilisé.");
        }
        verifierMotDePasse(motDePasse, "Le mot de passe");
        Utilisateur u = new Utilisateur();
        u.setPrenom(Affichage.limiter(prenom.trim(), 100, "Prénom"));
        u.setNom(Affichage.limiter(nom.trim(), 100, "Nom"));
        u.setEmail(emailPropre);
        u.setMotDePasse(passwordEncoder.encode(motDePasse));
        u.setRoleGlobal(role != null ? role : RoleGlobal.ETUDIANT);
        u.setActif(true);
        return utilisateurRepository.save(u);
    }

    public Utilisateur trouverParId(Long id) {
        return utilisateurRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable."));
    }

    public Utilisateur trouverParEmail(String email) {
        return utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable."));
    }

    /** Active / désactive un compte (colonne actif). Un compte inactif ne peut plus se connecter. */
    @Transactional
    public Utilisateur changerActif(Long id, String emailAdmin) {
        Utilisateur u = trouverParId(id);
        if (u.getEmail().equals(emailAdmin)) {
            throw new IllegalArgumentException("Vous ne pouvez pas désactiver votre propre compte.");
        }
        u.setActif(!u.isActif());
        return utilisateurRepository.save(u);
    }
}
