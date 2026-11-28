package ma.ensam.campusconnect.controllers;

import ma.ensam.campusconnect.services.ClubAffichageService;
import ma.ensam.campusconnect.services.PublicationAffichageService;
import ma.ensam.campusconnect.services.TableauDeBordService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HomeController {

    private final PublicationAffichageService publicationAffichageService;
    private final TableauDeBordService tableauDeBordService;
    private final ClubAffichageService clubAffichageService;

    public HomeController(PublicationAffichageService publicationAffichageService,
                          TableauDeBordService tableauDeBordService,
                          ClubAffichageService clubAffichageService) {
        this.publicationAffichageService = publicationAffichageService;
        this.tableauDeBordService = tableauDeBordService;
        this.clubAffichageService = clubAffichageService;
    }

    @GetMapping("/")
    public String racine() {
        return "redirect:/home";
    }

    /** Page de présentation publique. */
    @GetMapping("/presentation")
    public String presentation(Model model) {
        model.addAttribute("clubs", clubAffichageService.vitrine());
        return "auth/landing";
    }

    /** F14 : fil d'actualité (clubs suivis + publications de l'école). */
    @GetMapping("/home")
    public String home(@RequestParam(required = false) String type, Authentication auth, Model model) {
        String email = auth.getName();
        String filtre = (type == null || type.isBlank()) ? null : type;
        model.addAttribute("activePage", "home");
        model.addAttribute("feedType", filtre);
        model.addAttribute("stats", tableauDeBordService.stats(email));
        model.addAttribute("posts", publicationAffichageService.fil(email, filtre));
        model.addAttribute("recommendedClubs", tableauDeBordService.recommandes(email));
        model.addAttribute("memberships", tableauDeBordService.memberships(email));
        return "student/dashboard";
    }
}
