package ma.ensam.campusconnect.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/** Un rôle attribué dans un club (tableau « Rôles » de l'administrateur). */
@Getter
@AllArgsConstructor
public class RoleView {
    private final Long id;
    private final String utilisateur;
    private final String initiales;
    private final String email;
    private final String club;
    private final String role;   // RESPONSABLE_MEDIA | RESPONSABLE_ADHESION
    private final String date;
}
