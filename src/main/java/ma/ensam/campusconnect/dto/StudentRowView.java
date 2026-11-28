package ma.ensam.campusconnect.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/** Ligne du tableau « Comptes » de l'administrateur. */
@Getter
@AllArgsConstructor
public class StudentRowView {
    private final Long id;
    private final String nom;
    private final String initiales;
    private final String email;
    private final String roleGlobal;  // ADMIN | ETUDIANT
    private final boolean actif;
    private final long clubsCount;    // clubs où l'utilisateur est membre actif
}
