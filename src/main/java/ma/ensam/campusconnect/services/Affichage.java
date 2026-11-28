package ma.ensam.campusconnect.services;

import ma.ensam.campusconnect.enums.TypeRoleClub;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Petites fonctions de mise en forme partagées par les services d'affichage. */
public final class Affichage {

    private static final DateTimeFormatter JOUR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Affichage() {
    }

    /** "À l'instant", "Il y a 3 h", "Il y a 2 jours" ou "12/10/2026". */
    public static String dateRelative(LocalDateTime d) {
        if (d == null) return "";
        Duration diff = Duration.between(d, LocalDateTime.now());
        long min = diff.toMinutes();
        if (min < 1) return "À l'instant";
        if (min < 60) return "Il y a " + min + " min";
        long h = diff.toHours();
        if (h < 24) return "Il y a " + h + " h";
        long j = diff.toDays();
        if (j < 7) return "Il y a " + j + (j == 1 ? " jour" : " jours");
        return d.format(JOUR);
    }

    public static String date(LocalDateTime d) {
        return d == null ? "" : d.format(JOUR);
    }

    public static String libelleRole(TypeRoleClub role) {
        return role == TypeRoleClub.RESPONSABLE_MEDIA ? "Responsable média" : "Responsable adhésion";
    }

    /** Chaîne nettoyée, ou null si vide (champs facultatifs comme les URL d'images). */
    public static String nettoyer(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }

    /** Refuse un texte plus long que la colonne qui le reçoit. */
    public static String limiter(String s, int max, String champ) {
        if (s != null && s.length() > max) {
            throw new IllegalArgumentException(champ + " : " + max + " caractères au maximum.");
        }
        return s;
    }

    /** Texte sur plusieurs lignes : nettoyé et limité (un retour à la ligne compte pour un caractère). */
    public static String texteLong(String s, int max, String champ) {
        String propre = nettoyer(s);
        return propre == null ? null : limiter(propre.replace("\r\n", "\n"), max, champ);
    }

    /** URL facultative (colonnes VARCHAR(255)). */
    public static String url(String s, String champ) {
        return limiter(nettoyer(s), 255, champ);
    }
}
