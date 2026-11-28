package ma.ensam.campusconnect.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/** Un abonné du club (F13). */
@Getter
@AllArgsConstructor
public class AbonneView {
    private final String nom;
    private final String initiales;
    private final String email;
    private final String date;
}
