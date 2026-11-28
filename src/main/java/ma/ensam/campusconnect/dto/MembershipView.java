package ma.ensam.campusconnect.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class MembershipView {
    private final ClubView club;
    private final String statut;   // EN_ATTENTE | ACTIVE | INACTIVE
    private final String role;     // null, ou rôles séparés par des virgules

    /** "Responsable média", "Responsable adhésion" ou les deux ; null si simple membre. */
    public String getRoleLabel() {
        if (role == null) return null;
        boolean media = role.contains("RESPONSABLE_MEDIA");
        boolean adhesion = role.contains("RESPONSABLE_ADHESION");
        if (media && adhesion) return "Responsable média et adhésion";
        return media ? "Responsable média" : "Responsable adhésion";
    }
}
