package ma.ensam.campusconnect.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

/** Une adhésion vue par le responsable adhésion (demandes et membres). */
@Getter
@AllArgsConstructor
public class AdhesionView {
    private final Long id;
    private final String nom;
    private final String initiales;
    private final String email;
    private final String statut;        // EN_ATTENTE | ACTIVE | INACTIVE
    private final List<String> roles;   // rôles de l'étudiant dans ce club
    private final String date;
}
