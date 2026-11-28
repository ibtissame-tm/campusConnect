package ma.ensam.campusconnect.controllers;

import ma.ensam.campusconnect.services.ProfilService;
import ma.ensam.campusconnect.services.TableauDeBordService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** F2 : consultation et mise à jour du profil. */
@Controller
public class ProfilController {

    private final ProfilService profilService;
    private final TableauDeBordService tableauDeBordService;

    public ProfilController(ProfilService profilService, TableauDeBordService tableauDeBordService) {
        this.profilService = profilService;
        this.tableauDeBordService = tableauDeBordService;
    }

    @GetMapping("/profile")
    public String profile(Authentication auth, Model model) {
        String email = auth.getName();
        model.addAttribute("activePage", "profile");
        model.addAttribute("profile", profilService.profil(email));
        model.addAttribute("roleLabels", profilService.rolesLabels(email));
        model.addAttribute("followedClubs", tableauDeBordService.clubsSuivis(email));
        model.addAttribute("memberships", tableauDeBordService.memberships(email));
        return "student/profile";
    }

    @GetMapping("/settings")
    public String settings(Authentication auth, Model model) {
        model.addAttribute("activePage", "settings");
        model.addAttribute("profile", profilService.profil(auth.getName()));
        return "student/settings";
    }

    @PostMapping("/settings/profile")
    public String modifierProfil(@RequestParam String prenom,
                                 @RequestParam String nom,
                                 @RequestParam(required = false) String photoUrl,
                                 Authentication auth, RedirectAttributes ra) {
        profilService.modifierProfil(auth.getName(), prenom, nom, photoUrl);
        ra.addFlashAttribute("success", "Votre profil a été mis à jour.");
        return "redirect:/settings";
    }

    @PostMapping("/settings/password")
    public String changerMotDePasse(@RequestParam String motDePasseActuel,
                                    @RequestParam String nouveauMotDePasse,
                                    @RequestParam String confirmation,
                                    Authentication auth, RedirectAttributes ra) {
        profilService.changerMotDePasse(auth.getName(), motDePasseActuel, nouveauMotDePasse, confirmation);
        ra.addFlashAttribute("success", "Votre mot de passe a été modifié.");
        return "redirect:/settings#password";
    }
}
