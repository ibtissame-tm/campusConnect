package ma.ensam.campusconnect.controllers;

import ma.ensam.campusconnect.dto.ClubView;
import ma.ensam.campusconnect.enums.TypePublication;
import ma.ensam.campusconnect.enums.TypeRoleClub;
import ma.ensam.campusconnect.enums.Visibilite;
import ma.ensam.campusconnect.services.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Set;

/**
 * Espace responsable.
 * Responsable média : F8 (page du club), F9-F11 (publications), F13 (abonnés).
 * Responsable adhésion : F15 (ajouter un membre), F16 (membres), F17 (valider / désactiver).
 * Les droits sont vérifiés dans les services, pas seulement dans la page.
 */
@Controller
@RequestMapping("/club-management")
public class GestionClubController {

    private final GestionClubService gestionClubService;
    private final ClubService clubService;
    private final PublicationService publicationService;
    private final PublicationAffichageService publicationAffichageService;
    private final AdhesionService adhesionService;

    public GestionClubController(GestionClubService gestionClubService,
                                 ClubService clubService,
                                 PublicationService publicationService,
                                 PublicationAffichageService publicationAffichageService,
                                 AdhesionService adhesionService) {
        this.gestionClubService = gestionClubService;
        this.clubService = clubService;
        this.publicationService = publicationService;
        this.publicationAffichageService = publicationAffichageService;
        this.adhesionService = adhesionService;
    }

    @GetMapping
    public String page(@RequestParam(required = false) Long club, Authentication auth, Model model) {
        String email = auth.getName();
        List<ClubView> geres = gestionClubService.clubsGeres(email);
        if (geres.isEmpty()) {
            return "redirect:/home";
        }
        ClubView courant = geres.stream()
                .filter(c -> c.getId().equals(club))
                .findFirst()
                .orElse(geres.get(0));
        Long clubId = courant.getId();

        Set<TypeRoleClub> roles = gestionClubService.roles(email, clubId);
        boolean media = roles.contains(TypeRoleClub.RESPONSABLE_MEDIA);
        boolean adhesion = roles.contains(TypeRoleClub.RESPONSABLE_ADHESION);

        model.addAttribute("activePage", "management");
        model.addAttribute("managedClubs", geres);
        model.addAttribute("club", gestionClubService.club(clubId, courant));
        model.addAttribute("canManagePosts", media);
        model.addAttribute("canManageMemberships", adhesion);
        model.addAttribute("roleLabel", media && adhesion ? "Responsable média et adhésion"
                : media ? "Responsable média" : "Responsable adhésion");
        if (adhesion) {
            model.addAttribute("requests", gestionClubService.demandes(clubId));
            model.addAttribute("members", gestionClubService.membres(clubId));
            model.addAttribute("addableStudents", gestionClubService.etudiantsAjoutables(clubId));
        }
        if (media) {
            model.addAttribute("clubPosts", publicationAffichageService.pourGestion(clubId));
            model.addAttribute("followers", gestionClubService.abonnes(clubId));
        }
        return "club/management";
    }

    // ===================== Responsable média =====================

    @PostMapping("/{clubId}/page")
    public String modifierPage(@PathVariable Long clubId,
                               @RequestParam(required = false) String description,
                               @RequestParam(required = false) String logoUrl,
                               @RequestParam(required = false) String couvertureUrl,
                               Authentication auth, RedirectAttributes ra) {
        clubService.modifierPageClub(clubId, auth.getName(), description, logoUrl, couvertureUrl);
        ra.addFlashAttribute("success", "La page du club a été mise à jour.");
        return retour(clubId, "page");
    }

    @PostMapping("/{clubId}/posts")
    public String publier(@PathVariable Long clubId,
                          @RequestParam String contenu,
                          @RequestParam(required = false) String imageUrl,
                          @RequestParam TypePublication type,
                          @RequestParam Visibilite visibilite,
                          Authentication auth, RedirectAttributes ra) {
        publicationService.publier(auth.getName(), clubId, contenu, imageUrl, type, visibilite);
        ra.addFlashAttribute("success", "La publication a été publiée.");
        return retour(clubId, "posts");
    }

    @PostMapping("/{clubId}/posts/{id}/edit")
    public String modifierPublication(@PathVariable Long clubId, @PathVariable Long id,
                                      @RequestParam String contenu,
                                      @RequestParam(required = false) String imageUrl,
                                      @RequestParam TypePublication type,
                                      @RequestParam Visibilite visibilite,
                                      Authentication auth, RedirectAttributes ra) {
        publicationService.modifier(id, auth.getName(), contenu, imageUrl, type, visibilite);
        ra.addFlashAttribute("success", "La publication a été modifiée.");
        return retour(clubId, "posts");
    }

    @PostMapping("/{clubId}/posts/{id}/delete")
    public String supprimerPublication(@PathVariable Long clubId, @PathVariable Long id,
                                       Authentication auth, RedirectAttributes ra) {
        publicationService.supprimer(id, auth.getName());
        ra.addFlashAttribute("success", "La publication a été supprimée.");
        return retour(clubId, "posts");
    }

    // ===================== Responsable adhésion =====================

    @PostMapping("/{clubId}/members")
    public String ajouterMembre(@PathVariable Long clubId, @RequestParam Long utilisateurId,
                                Authentication auth, RedirectAttributes ra) {
        adhesionService.ajouterMembre(clubId, utilisateurId, auth.getName());
        ra.addFlashAttribute("success", "L'étudiant a été ajouté comme membre actif.");
        return retour(clubId, "members");
    }

    @PostMapping("/{clubId}/adhesions/{id}/accept")
    public String valider(@PathVariable Long clubId, @PathVariable Long id,
                          @RequestParam(defaultValue = "requests") String onglet,
                          Authentication auth, RedirectAttributes ra) {
        adhesionService.valider(id, auth.getName());
        ra.addFlashAttribute("success", "L'adhésion est maintenant active.");
        return retour(clubId, onglet);
    }

    @PostMapping("/{clubId}/adhesions/{id}/deactivate")
    public String desactiver(@PathVariable Long clubId, @PathVariable Long id,
                             @RequestParam(defaultValue = "members") String onglet,
                             Authentication auth, RedirectAttributes ra) {
        adhesionService.desactiver(id, auth.getName());
        ra.addFlashAttribute("success", "requests".equals(onglet)
                ? "La demande a été refusée." : "L'adhésion a été désactivée.");
        return retour(clubId, onglet);
    }

    private String retour(Long clubId, String onglet) {
        if (!List.of("page", "posts", "followers", "requests", "members").contains(onglet)) {
            onglet = "members";
        }
        return "redirect:/club-management?club=" + clubId + "#" + onglet;
    }
}
