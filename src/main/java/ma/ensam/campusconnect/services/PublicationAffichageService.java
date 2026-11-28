package ma.ensam.campusconnect.services;

import ma.ensam.campusconnect.dto.ClubView;
import ma.ensam.campusconnect.dto.PostView;
import ma.ensam.campusconnect.entities.Adhesion;
import ma.ensam.campusconnect.entities.Publication;
import ma.ensam.campusconnect.entities.RoleClub;
import ma.ensam.campusconnect.entities.Utilisateur;
import ma.ensam.campusconnect.enums.RoleGlobal;
import ma.ensam.campusconnect.enums.StatutAdhesion;
import ma.ensam.campusconnect.enums.TypePublication;
import ma.ensam.campusconnect.enums.Visibilite;
import ma.ensam.campusconnect.repositories.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Lecture des publications selon les règles d'accès du livrable (section 3.3). */
@Service
public class PublicationAffichageService {

    private static final int LIMITE = 50;

    private final PublicationRepository publicationRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final AbonnementRepository abonnementRepository;
    private final AdhesionRepository adhesionRepository;
    private final RoleClubRepository roleClubRepository;

    public PublicationAffichageService(PublicationRepository publicationRepository,
                                       UtilisateurRepository utilisateurRepository,
                                       AbonnementRepository abonnementRepository,
                                       AdhesionRepository adhesionRepository,
                                       RoleClubRepository roleClubRepository) {
        this.publicationRepository = publicationRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.abonnementRepository = abonnementRepository;
        this.adhesionRepository = adhesionRepository;
        this.roleClubRepository = roleClubRepository;
    }

    // ===================== Pages =====================

    /** F14 : fil = publications des clubs suivis + publications de l'école, par date décroissante. */
    @Transactional(readOnly = true)
    public List<PostView> fil(String email, String type) {
        Utilisateur u = utilisateur(email);
        Set<Long> suivis = abonnementRepository.findByUtilisateurId(u.getId()).stream()
                .map(a -> a.getClub().getId())
                .collect(Collectors.toSet());
        return versVues(visibles(u, publicationRepository.findAllByOrderByDateCreationDesc())
                .filter(p -> p.estAnnonce() || suivis.contains(p.getClub().getId()))
                .filter(p -> type == null || type.isBlank() || p.getType().name().equals(type)));
    }

    /** F20 : compétitions (type COMPETITION) ; scope = all | following. */
    @Transactional(readOnly = true)
    public List<PostView> competitions(String email, String scope) {
        Utilisateur u = utilisateur(email);
        Set<Long> suivis = abonnementRepository.findByUtilisateurId(u.getId()).stream()
                .map(a -> a.getClub().getId())
                .collect(Collectors.toSet());
        boolean seulementMesClubs = "following".equals(scope);
        return versVues(visibles(u, publicationRepository.findAllByOrderByDateCreationDesc())
                .filter(p -> p.getType() == TypePublication.COMPETITION)
                .filter(p -> !seulementMesClubs || (!p.estAnnonce() && suivis.contains(p.getClub().getId()))));
    }

    /** F7 / F18 : publications de la page d'un club. */
    @Transactional(readOnly = true)
    public List<PostView> duClub(String email, Long clubId) {
        Utilisateur u = utilisateur(email);
        return versVues(visibles(u, publicationRepository.findByClubIdOrderByDateCreationDesc(clubId)));
    }

    /** Espace responsable : toutes les publications du club (publiques et privées). */
    @Transactional(readOnly = true)
    public List<PostView> pourGestion(Long clubId) {
        return publicationRepository.findByClubIdOrderByDateCreationDesc(clubId).stream()
                .map(this::versVue).toList();
    }

    /** Administration : publications de l'école (sans club). */
    @Transactional(readOnly = true)
    public List<PostView> ecole() {
        return publicationRepository.findByClubIsNullOrderByDateCreationDesc().stream()
                .map(this::versVue).toList();
    }

    /** Membre actif, responsable du club ou administrateur. */
    @Transactional(readOnly = true)
    public boolean peutVoirPrivees(String email, Long clubId) {
        Utilisateur u = utilisateur(email);
        return u.getRoleGlobal() == RoleGlobal.ADMIN || clubsMembre(u).contains(clubId);
    }

    // ===================== Règles d'accès =====================

    /**
     * - une publication d'un club désactivé n'est pas affichée ;
     * - une publication PRIVEE n'est affichée qu'aux membres actifs du club, à ses responsables
     *   et à l'administrateur principal ;
     * - une publication de l'école est toujours publique.
     */
    private Stream<Publication> visibles(Utilisateur u, List<Publication> publications) {
        boolean admin = u.getRoleGlobal() == RoleGlobal.ADMIN;
        Set<Long> membre = clubsMembre(u);
        return publications.stream()
                .filter(p -> p.estAnnonce() || p.getClub().isActif())
                .filter(p -> admin
                        || p.getVisibilite() != Visibilite.PRIVEE
                        || (!p.estAnnonce() && membre.contains(p.getClub().getId())));
    }

    /** Clubs où l'utilisateur est membre ACTIF ou responsable. */
    private Set<Long> clubsMembre(Utilisateur u) {
        Set<Long> ids = new HashSet<>();
        for (Adhesion a : adhesionRepository.findByUtilisateurId(u.getId())) {
            if (a.getStatut() == StatutAdhesion.ACTIVE) ids.add(a.getClub().getId());
        }
        for (RoleClub r : roleClubRepository.findByUtilisateurId(u.getId())) {
            ids.add(r.getClub().getId());
        }
        return ids;
    }

    // ===================== Conversion en vues =====================

    private List<PostView> versVues(Stream<Publication> flux) {
        return flux.limit(LIMITE).map(this::versVue).toList();
    }

    private PostView versVue(Publication p) {
        PostView v = new PostView();
        v.setId(p.getId());
        String contenu = p.getContenu() == null ? "" : p.getContenu().trim();
        int saut = contenu.indexOf('\n');
        v.setTitre(saut < 0 ? contenu : contenu.substring(0, saut).trim());
        v.setTexte(saut < 0 ? "" : contenu.substring(saut + 1).trim());
        v.setContenu(contenu);
        v.setType(p.getType() == null ? TypePublication.ACTUALITE.name() : p.getType().name());
        v.setVisibilite(p.getVisibilite() == null ? Visibilite.PUBLIQUE.name() : p.getVisibilite().name());
        v.setDatePublication(Affichage.dateRelative(p.getDateCreation()));
        v.setModifiee(p.getDateModification() != null && p.getDateCreation() != null
                && p.getDateModification().isAfter(p.getDateCreation().plusMinutes(1)));
        v.setImageUrl(Affichage.nettoyer(p.getImageUrl()));
        v.setAuteur(p.getAuteur() == null ? "" : p.getAuteur().getPrenom() + " " + p.getAuteur().getNom());
        v.setClub(p.estAnnonce() ? ClubView.ecole() : ClubView.leger(p.getClub()));
        return v;
    }

    private Utilisateur utilisateur(String email) {
        return utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable."));
    }
}
