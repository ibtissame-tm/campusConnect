package ma.ensam.campusconnect.controllers;

import ma.ensam.campusconnect.services.PublicationAffichageService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** F20 : consultation des compétitions (sans inscription). */
@Controller
public class FeedController {

    private final PublicationAffichageService publicationAffichageService;

    public FeedController(PublicationAffichageService publicationAffichageService) {
        this.publicationAffichageService = publicationAffichageService;
    }

    @GetMapping("/competitions")
    public String competitions(@RequestParam(defaultValue = "all") String scope,
                               Authentication auth, Model model) {
        model.addAttribute("activePage", "competitions");
        model.addAttribute("scope", scope);
        model.addAttribute("competitions", publicationAffichageService.competitions(auth.getName(), scope));
        return "student/competitions";
    }
}
