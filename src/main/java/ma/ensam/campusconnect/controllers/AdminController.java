package ma.ensam.campusconnect.controllers;

import ma.ensam.campusconnect.enums.RoleGlobal;
import ma.ensam.campusconnect.enums.TypePublication;
import ma.ensam.campusconnect.enums.TypeRoleClub;
import ma.ensam.campusconnect.services.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Administrateur principal (rôle ADMIN) :
 * F3 clubs, F4 comptes, F5 rôles dans les clubs, F6 publications de l'école.
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;
    private final ClubService clubService;
    private final UtilisateurService utilisateurService;
    private final RoleClubService roleClubService;
    private final PublicationService publicationService;
    private final PublicationAffichageService publicationAffichageService;

    public AdminController(AdminService adminService,
                           ClubService clubService,
                           UtilisateurService utilisateurService,
                           RoleClubService roleClubService,
                           PublicationService publicationService,
                           PublicationAffichageService publicationAffichageService) {
        this.adminService = adminService;
        this.clubService = clubService;
        this.utilisateurService = utilisateurService;
        this.roleClubService = roleClubService;
        this.publicationService = publicationService;
        this.publicationAffichageService = publicationAffichageService;
    }

    @GetMapping
    public String dashboard(@RequestParam(defaultValue = "") String q, Model model) {
        model.addAttribute("activePage", "admin");
        model.addAttribute("stats", adminService.stats());
        model.addAttribute("activity", adminService.activite());
        model.addAttribute("clubs", adminService.clubs());
        model.addAttribute("accounts", adminService.comptes(q));
        model.addAttribute("roles", adminService.roles());
        model.addAttribute("students", adminService.etudiants());
        model.addAttribute("schoolPosts", publicationAffichageService.ecole());
        model.addAttribute("typesRoles", TypeRoleClub.values());
        model.addAttribute("q", q);
        return "admin/dashboard";
    }

    // ===================== F3 : clubs =====================

    @PostMapping("/clubs")
    public String creerClub(@RequestParam String nom,
                            @RequestParam(required = false) String description,
                            @RequestParam(required = false) String logoUrl,
                            @RequestParam(required = false) String couvertureUrl,
                            RedirectAttributes ra) {
        clubService.creerClub(nom, description, logoUrl, couvertureUrl);
        ra.addFlashAttribute("success", "Le club « " + nom.trim() + " » a été créé.");
        return "redirect:/admin#clubs";
    }

    @PostMapping("/clubs/{id}/edit")
    public String modifierClub(@PathVariable Long id,
                               @RequestParam String nom,
                               @RequestParam(required = false) String description,
                               @RequestParam(required = false) String logoUrl,
                               @RequestParam(required = false) String couvertureUrl,
                               RedirectAttributes ra) {
        clubService.modifierClub(id, nom, description, logoUrl, couvertureUrl);
        ra.addFlashAttribute("success", "Le club a été modifié.");
        return "redirect:/admin#clubs";
    }

    @PostMapping("/clubs/{id}/toggle")
    public String activerClub(@PathVariable Long id, RedirectAttributes ra) {
        boolean actif = clubService.changerActif(id).isActif();
        ra.addFlashAttribute("success", actif ? "Le club a été réactivé." : "Le club a été désactivé.");
        return "redirect:/admin#clubs";
    }

    @PostMapping("/clubs/{id}/delete")
    public String supprimerClub(@PathVariable Long id, RedirectAttributes ra) {
        clubService.supprimerClub(id);
        ra.addFlashAttribute("success", "Le club a été supprimé.");
        return "redirect:/admin#clubs";
    }

    // ===================== F4 : comptes =====================

    @PostMapping("/accounts")
    public String creerCompte(@RequestParam String prenom,
                              @RequestParam String nom,
                              @RequestParam String email,
                              @RequestParam String motDePasse,
                              @RequestParam RoleGlobal roleGlobal,
                              RedirectAttributes ra) {
        utilisateurService.creerUtilisateur(prenom, nom, email, motDePasse, roleGlobal);
        ra.addFlashAttribute("success", "Le compte de " + prenom.trim() + " " + nom.trim() + " a été créé.");
        return "redirect:/admin#accounts";
    }

    @PostMapping("/accounts/{id}/toggle")
    public String activerCompte(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        boolean actif = utilisateurService.changerActif(id, auth.getName()).isActif();
        ra.addFlashAttribute("success", actif ? "Le compte a été réactivé." : "Le compte a été désactivé.");
        return "redirect:/admin#accounts";
    }

    // ===================== F5 : rôles dans les clubs =====================

    @PostMapping("/roles")
    public String attribuerRole(@RequestParam Long utilisateurId,
                                @RequestParam Long clubId,
                                @RequestParam TypeRoleClub role,
                                RedirectAttributes ra) {
        roleClubService.attribuerRole(utilisateurId, clubId, role);
        ra.addFlashAttribute("success", "Le rôle a été attribué (l'étudiant devient membre actif du club).");
        return "redirect:/admin#roles";
    }

    @PostMapping("/roles/{id}/delete")
    public String retirerRole(@PathVariable Long id, RedirectAttributes ra) {
        roleClubService.retirerRole(id);
        ra.addFlashAttribute("success", "Le rôle a été retiré.");
        return "redirect:/admin#roles";
    }

    // ===================== F6 : publications de l'école =====================

    @PostMapping("/posts")
    public String publier(@RequestParam String contenu,
                          @RequestParam(required = false) String imageUrl,
                          @RequestParam TypePublication type,
                          Authentication auth, RedirectAttributes ra) {
        publicationService.publier(auth.getName(), null, contenu, imageUrl, type, null);
        ra.addFlashAttribute("success", "La publication de l'école a été publiée.");
        return "redirect:/admin#posts";
    }

    @PostMapping("/posts/{id}/edit")
    public String modifierPublication(@PathVariable Long id,
                                      @RequestParam String contenu,
                                      @RequestParam(required = false) String imageUrl,
                                      @RequestParam TypePublication type,
                                      Authentication auth, RedirectAttributes ra) {
        publicationService.modifier(id, auth.getName(), contenu, imageUrl, type, null);
        ra.addFlashAttribute("success", "La publication a été modifiée.");
        return "redirect:/admin#posts";
    }

    @PostMapping("/posts/{id}/delete")
    public String supprimerPublication(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        publicationService.supprimer(id, auth.getName());
        ra.addFlashAttribute("success", "La publication a été supprimée.");
        return "redirect:/admin#posts";
    }
}
