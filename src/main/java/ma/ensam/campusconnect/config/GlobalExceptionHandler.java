package ma.ensam.campusconnect.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.support.RequestContextUtils;

import java.util.Set;

/**
 * Les erreurs métier (IllegalArgumentException) ne doivent pas produire une page d'erreur :
 * on revient sur la page précédente avec un message (attribut flash "error").
 * Les refus d'accès (AccessDeniedException) sont laissés à Spring Security (page 403).
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Set<String> ONGLETS = Set.of(
            "clubs", "accounts", "roles", "posts", "page", "members", "requests", "password");

    @ExceptionHandler(IllegalArgumentException.class)
    public String erreurMetier(IllegalArgumentException e, HttpServletRequest request) {
        return retour(request, e.getMessage());
    }

    @ExceptionHandler({MissingServletRequestParameterException.class,
            MethodArgumentTypeMismatchException.class})
    public String formulaireIncomplet(Exception e, HttpServletRequest request) {
        return retour(request, "Le formulaire est incomplet ou invalide.");
    }

    /** Filet de sécurité : valeur refusée par la base (trop longue, doublon simultané…). */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public String valeurRefusee(DataIntegrityViolationException e, HttpServletRequest request) {
        return retour(request, "Une valeur saisie est trop longue ou déjà utilisée.");
    }

    private String retour(HttpServletRequest request, String message) {
        RequestContextUtils.getOutputFlashMap(request).put("error", message);
        String referer = request.getHeader("Referer");
        if (referer != null) {
            // on ne garde que le chemin local, jamais une URL externe
            String base = request.getScheme() + "://" + request.getServerName();
            int debut = referer.indexOf('/', referer.indexOf("//") + 2);
            if (referer.startsWith(base) && debut > 0) {
                return "redirect:" + referer.substring(debut) + onglet(request);
            }
        }
        return "redirect:/home";
    }

    /**
     * Ancre de l'onglet d'où vient le formulaire en erreur : le navigateur n'envoie pas
     * l'ancre dans le Referer, on la retrouve à partir de l'adresse du formulaire.
     */
    private String onglet(HttpServletRequest request) {
        if (!"POST".equals(request.getMethod())) return "";
        String[] parties = request.getRequestURI().substring(request.getContextPath().length()).split("/");
        // parties[0] est vide : /admin/{onglet}, /club-management/{clubId}/{action}, /settings/password
        String section = parties.length > 1 ? parties[1] : "";
        String nom = switch (section) {
            case "admin" -> parties.length > 2 ? parties[2] : "";
            case "club-management" -> parties.length > 3 ? parties[3] : "";
            case "settings" -> parties.length > 2 ? parties[2] : "";
            default -> "";
        };
        if ("adhesions".equals(nom)) {
            nom = "requests".equals(request.getParameter("onglet")) ? "requests" : "members";
        }
        return ONGLETS.contains(nom) ? "#" + nom : "";
    }
}
