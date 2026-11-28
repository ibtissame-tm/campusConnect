package ma.ensam.campusconnect.dto;

import lombok.Getter;
import ma.ensam.campusconnect.entities.Utilisateur;

import java.util.ArrayList;
import java.util.List;

/** Utilisateur affiché (sidebar, liste des membres d'un club...). */
@Getter
public class StudentView {

    private final Long id;
    private final String prenom;
    private final String nom;
    private final String email;
    private final String initiales;
    private final String photoUrl;

    /** Rôles dans le club affiché : RESPONSABLE_MEDIA / RESPONSABLE_ADHESION. */
    private final List<String> roles;

    public StudentView(Utilisateur u) {
        this(u, new ArrayList<>());
    }

    public StudentView(Utilisateur u, List<String> roles) {
        this.id = u.getId();
        this.prenom = u.getPrenom() == null ? "" : u.getPrenom();
        this.nom = u.getNom() == null ? "" : u.getNom();
        this.email = u.getEmail() == null ? "" : u.getEmail();
        this.photoUrl = (u.getPhotoUrl() == null || u.getPhotoUrl().isBlank()) ? null : u.getPhotoUrl();

        String p = prenom.isEmpty() ? "" : prenom.substring(0, 1);
        String n = nom.isEmpty() ? "" : nom.substring(0, 1);
        this.initiales = (p + n).toUpperCase();
        this.roles = roles == null ? new ArrayList<>() : new ArrayList<>(roles);
    }

    public String getNomComplet() {
        return (prenom + " " + nom).trim();
    }
}
