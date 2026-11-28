package ma.ensam.campusconnect.controllers;

import ma.ensam.campusconnect.dto.ClubView;
import ma.ensam.campusconnect.services.AbonnementService;
import ma.ensam.campusconnect.services.AdhesionService;
import ma.ensam.campusconnect.services.ClubAffichageService;
import ma.ensam.campusconnect.services.PublicationAffichageService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.net.URI;
import java.util.List;

/** F7 (liste et page d'un club), F12 (suivre), F19 (demander à adhérer). */
@Controller
@RequestMapping("/clubs")
public class ClubController {

    private static final int TAILLE_PAGE = 9;

    private final ClubAffichageService clubAffichageService;
    private final AbonnementService abonnementService;
    private final AdhesionService adhesionService;
    private final PublicationAffichageService publicationAffichageService;

    public ClubController(ClubAffichageService clubAffichageService,
                          AbonnementService abonnementService,
                          AdhesionService adhesionService,
                          PublicationAffichageService publicationAffichageService) {
        this.clubAffichageService = clubAffichageService;
        this.abonnementService = abonnementService;
        this.adhesionService = adhesionService;
        this.publicationAffichageService = publicationAffichageService;
    }

    @GetMapping
    public String liste(@RequestParam(defaultValue = "") String q,
                        @RequestParam(defaultValue = "all") String filter,
                        @RequestParam(defaultValue = "popular") String sort,
                        @RequestParam(defaultValue = "1") int page,
                        Authentication auth, Model model) {

        List<ClubView> tous = clubAffichageService.lister(auth.getName(), q, filter, sort);

        int totalPages = Math.max(1, (int) Math.ceil(tous.size() / (double) TAILLE_PAGE));
        int pageCourante = Math.min(Math.max(page, 1), totalPages);
        int debut = (pageCourante - 1) * TAILLE_PAGE;
        int fin = Math.min(debut + TAILLE_PAGE, tous.size());

        model.addAttribute("activePage", "clubs");
        model.addAttribute("clubs", tous.subList(debut, fin));
        model.addAttribute("q", q);
        model.addAttribute("filter", filter);
        model.addAttribute("sort", sort);
        model.addAttribute("page", pageCourante);
        model.addAttribute("totalPages", totalPages);
        return "student/clubs";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Authentication auth, Model model) {
        String email = auth.getName();
        model.addAttribute("activePage", "clubs");
        model.addAttribute("club", clubAffichageService.detail(email, id));
        model.addAttribute("posts", publicationAffichageService.duClub(email, id));
        model.addAttribute("canSeePrivate", publicationAffichageService.peutVoirPrivees(email, id));
        return "club/detail";
    }

    @PostMapping("/{id}/follow")
    public String suivre(@PathVariable Long id, Authentication auth,
                         @RequestHeader(value = "Referer", required = false) String referer) {
        abonnementService.suivre(auth.getName(), id);
        return retour(referer, id);
    }

    @PostMapping("/{id}/unfollow")
    public String nePlusSuivre(@PathVariable Long id, Authentication auth,
                               @RequestHeader(value = "Referer", required = false) String referer) {
        abonnementService.nePlusSuivre(auth.getName(), id);
        return retour(referer, id);
    }

    @PostMapping("/{id}/join")
    public String rejoindre(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        adhesionService.demanderAdhesion(auth.getName(), id);   // statut EN_ATTENTE
        ra.addFlashAttribute("success", "Votre demande d'adhésion a été envoyée au responsable adhésion.");
        return "redirect:/clubs/" + id;
    }

    /**
     * Revient sur la page d'où l'on vient (page club, accueil ou liste des clubs),
     * en gardant les paramètres : recherche, filtre, tri et page de la liste.
     */
    private String retour(String referer, Long id) {
        if (referer != null) {
            try {
                URI origine = URI.create(referer);
                String chemin = origine.getRawPath();
                String requete = origine.getRawQuery() == null ? "" : "?" + origine.getRawQuery();
                if (("/clubs/" + id).equals(chemin)) return "redirect:/clubs/" + id;
                if ("/home".equals(chemin) || "/clubs".equals(chemin)) return "redirect:" + chemin + requete;
            } catch (IllegalArgumentException e) {
                // Referer illisible : on revient à la liste.
            }
        }
        return "redirect:/clubs";
    }
}
