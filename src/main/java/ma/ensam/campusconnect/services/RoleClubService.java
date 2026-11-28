package ma.ensam.campusconnect.services;

import ma.ensam.campusconnect.entities.Club;
import ma.ensam.campusconnect.entities.RoleClub;
import ma.ensam.campusconnect.entities.Utilisateur;
import ma.ensam.campusconnect.enums.RoleGlobal;
import ma.ensam.campusconnect.enums.TypeRoleClub;
import ma.ensam.campusconnect.repositories.ClubRepository;
import ma.ensam.campusconnect.repositories.RoleClubRepository;
import ma.ensam.campusconnect.repositories.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** F5 : l'administrateur principal attribue (ou retire) un rôle dans un club. */
@Service
public class RoleClubService {

    private final RoleClubRepository roleClubRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final ClubRepository clubRepository;
    private final AdhesionService adhesionService;

    public RoleClubService(RoleClubRepository roleClubRepository,
                           UtilisateurRepository utilisateurRepository,
                           ClubRepository clubRepository,
                           AdhesionService adhesionService) {
        this.roleClubRepository = roleClubRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.clubRepository = clubRepository;
        this.adhesionService = adhesionService;
    }

    @Transactional
    public RoleClub attribuerRole(Long utilisateurId, Long clubId, TypeRoleClub role) {
        if (role == null) {
            throw new IllegalArgumentException("Choisissez un rôle.");
        }
        if (roleClubRepository.existsByUtilisateurIdAndClubIdAndRole(utilisateurId, clubId, role)) {
            throw new IllegalArgumentException("Cet utilisateur possède déjà ce rôle dans ce club.");
        }
        Utilisateur utilisateur = utilisateurRepository.findById(utilisateurId)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable."));
        if (utilisateur.getRoleGlobal() != RoleGlobal.ETUDIANT) {
            throw new IllegalArgumentException("Un rôle de club ne peut être attribué qu'à un étudiant.");
        }
        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new IllegalArgumentException("Club introuvable."));

        RoleClub roleClub = new RoleClub();
        roleClub.setUtilisateur(utilisateur);
        roleClub.setClub(club);
        roleClub.setRole(role);
        RoleClub enregistre = roleClubRepository.save(roleClub);

        // Règle du livrable : un responsable devient automatiquement membre actif de son club.
        adhesionService.activerAdhesion(utilisateur, club);
        return enregistre;
    }

    /** Retire le rôle (l'adhésion reste active : le responsable adhésion pourra la désactiver). */
    @Transactional
    public void retirerRole(Long id) {
        RoleClub r = roleClubRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Rôle introuvable."));
        roleClubRepository.delete(r);
    }
}
