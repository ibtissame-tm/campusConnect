package ma.ensam.campusconnect.services;

import ma.ensam.campusconnect.entities.Abonnement;
import ma.ensam.campusconnect.entities.Club;
import ma.ensam.campusconnect.entities.Utilisateur;
import ma.ensam.campusconnect.repositories.AbonnementRepository;
import ma.ensam.campusconnect.repositories.ClubRepository;
import ma.ensam.campusconnect.repositories.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** F12 : suivre et ne plus suivre un club (indépendant de l'adhésion). */
@Service
public class AbonnementService {

    private final AbonnementRepository abonnementRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final ClubRepository clubRepository;

    public AbonnementService(AbonnementRepository abonnementRepository,
                             UtilisateurRepository utilisateurRepository,
                             ClubRepository clubRepository) {
        this.abonnementRepository = abonnementRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.clubRepository = clubRepository;
    }

    @Transactional
    public void suivre(String email, Long clubId) {
        Utilisateur utilisateur = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable."));
        Club club = clubRepository.findById(clubId)
                .filter(Club::isActif)
                .orElseThrow(() -> new IllegalArgumentException("Club introuvable."));

        if (abonnementRepository.existsByUtilisateurIdAndClubId(utilisateur.getId(), clubId)) {
            return;   // déjà abonné : rien à faire (UNIQUE utilisateur_id, club_id)
        }
        Abonnement abonnement = new Abonnement();
        abonnement.setUtilisateur(utilisateur);
        abonnement.setClub(club);
        abonnementRepository.save(abonnement);
    }

    @Transactional
    public void nePlusSuivre(String email, Long clubId) {
        Utilisateur utilisateur = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable."));
        abonnementRepository.findByUtilisateurIdAndClubId(utilisateur.getId(), clubId)
                .ifPresent(abonnementRepository::delete);
    }
}
