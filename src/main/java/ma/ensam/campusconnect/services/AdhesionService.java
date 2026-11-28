package ma.ensam.campusconnect.services;

import ma.ensam.campusconnect.entities.Adhesion;
import ma.ensam.campusconnect.entities.Club;
import ma.ensam.campusconnect.entities.Utilisateur;
import ma.ensam.campusconnect.enums.RoleGlobal;
import ma.ensam.campusconnect.enums.StatutAdhesion;
import ma.ensam.campusconnect.enums.TypeRoleClub;
import ma.ensam.campusconnect.repositories.AdhesionRepository;
import ma.ensam.campusconnect.repositories.ClubRepository;
import ma.ensam.campusconnect.repositories.RoleClubRepository;
import ma.ensam.campusconnect.repositories.UtilisateurRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * F19 : l'étudiant demande à adhérer (statut EN_ATTENTE).
 * F15 / F17 : le responsable adhésion ajoute un membre, valide une demande ou désactive une adhésion.
 */
@Service
public class AdhesionService {

    private final AdhesionRepository adhesionRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final ClubRepository clubRepository;
    private final RoleClubRepository roleClubRepository;

    public AdhesionService(AdhesionRepository adhesionRepository,
                           UtilisateurRepository utilisateurRepository,
                           ClubRepository clubRepository,
                           RoleClubRepository roleClubRepository) {
        this.adhesionRepository = adhesionRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.clubRepository = clubRepository;
        this.roleClubRepository = roleClubRepository;
    }

    private Utilisateur utilisateur(String email) {
        return utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable."));
    }

    private Club clubActif(Long clubId) {
        return clubRepository.findById(clubId)
                .filter(Club::isActif)
                .orElseThrow(() -> new IllegalArgumentException("Club introuvable."));
    }

    private void verifierResponsableAdhesion(Utilisateur u, Long clubId) {
        if (!roleClubRepository.existsByUtilisateurIdAndClubIdAndRole(
                u.getId(), clubId, TypeRoleClub.RESPONSABLE_ADHESION)) {
            throw new AccessDeniedException("Vous n'êtes pas responsable adhésion de ce club.");
        }
    }

    /** F19 : demande d'adhésion. Une nouvelle demande est possible après une adhésion INACTIVE. */
    @Transactional
    public void demanderAdhesion(String email, Long clubId) {
        Utilisateur u = utilisateur(email);
        if (u.getRoleGlobal() != RoleGlobal.ETUDIANT) {
            throw new IllegalArgumentException("Seuls les étudiants peuvent adhérer à un club.");
        }
        Club club = clubActif(clubId);

        Optional<Adhesion> existante = adhesionRepository.findByUtilisateurIdAndClubId(u.getId(), clubId);
        if (existante.isPresent()) {
            Adhesion a = existante.get();
            if (a.getStatut() != StatutAdhesion.INACTIVE) {
                throw new IllegalArgumentException("Une demande ou une adhésion existe déjà pour ce club.");
            }
            a.setStatut(StatutAdhesion.EN_ATTENTE);
            a.setDateAdhesion(LocalDateTime.now());
            adhesionRepository.save(a);
            return;
        }
        Adhesion adhesion = new Adhesion();
        adhesion.setUtilisateur(u);
        adhesion.setClub(club);
        adhesion.setStatut(StatutAdhesion.EN_ATTENTE);
        adhesionRepository.save(adhesion);
    }

    /** F17 : valider une demande (EN_ATTENTE → ACTIVE) ou réactiver une adhésion. */
    @Transactional
    public void valider(Long adhesionId, String emailResponsable) {
        Adhesion a = adhesionGeree(adhesionId, emailResponsable);
        a.setStatut(StatutAdhesion.ACTIVE);
        adhesionRepository.save(a);
    }

    /** F17 : refuser une demande ou désactiver une adhésion (→ INACTIVE). */
    @Transactional
    public void desactiver(Long adhesionId, String emailResponsable) {
        Adhesion a = adhesionGeree(adhesionId, emailResponsable);
        // Règle du livrable : un responsable reste membre actif de son club.
        if (roleClubRepository.existsByUtilisateurIdAndClubId(
                a.getUtilisateur().getId(), a.getClub().getId())) {
            throw new IllegalArgumentException(
                    "Cet étudiant est responsable du club : l'administrateur doit d'abord retirer son rôle.");
        }
        a.setStatut(StatutAdhesion.INACTIVE);
        adhesionRepository.save(a);
    }

    /** F15 : ajouter directement un étudiant comme membre actif. */
    @Transactional
    public void ajouterMembre(Long clubId, Long utilisateurId, String emailResponsable) {
        Utilisateur responsable = utilisateur(emailResponsable);
        verifierResponsableAdhesion(responsable, clubId);
        Utilisateur etudiant = utilisateurRepository.findById(utilisateurId)
                .filter(x -> x.getRoleGlobal() == RoleGlobal.ETUDIANT)
                .orElseThrow(() -> new IllegalArgumentException("Étudiant introuvable."));
        activerAdhesion(etudiant, clubActif(clubId));
    }

    /**
     * Crée ou active l'adhésion d'un étudiant (utilisé aussi lors de l'attribution d'un rôle :
     * « un responsable devient automatiquement membre actif de son club »).
     */
    @Transactional
    public void activerAdhesion(Utilisateur etudiant, Club club) {
        Adhesion a = adhesionRepository.findByUtilisateurIdAndClubId(etudiant.getId(), club.getId())
                .orElseGet(() -> {
                    Adhesion n = new Adhesion();
                    n.setUtilisateur(etudiant);
                    n.setClub(club);
                    return n;
                });
        a.setStatut(StatutAdhesion.ACTIVE);
        adhesionRepository.save(a);
    }

    private Adhesion adhesionGeree(Long adhesionId, String emailResponsable) {
        Adhesion a = adhesionRepository.findById(adhesionId)
                .orElseThrow(() -> new IllegalArgumentException("Adhésion introuvable."));
        verifierResponsableAdhesion(utilisateur(emailResponsable), a.getClub().getId());
        if (!a.getClub().isActif()) {
            throw new IllegalArgumentException("Ce club est désactivé.");
        }
        return a;
    }
}
