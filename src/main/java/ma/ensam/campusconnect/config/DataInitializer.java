package ma.ensam.campusconnect.config;

import ma.ensam.campusconnect.enums.RoleGlobal;
import ma.ensam.campusconnect.repositories.UtilisateurRepository;
import ma.ensam.campusconnect.services.UtilisateurService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Crée l'administrateur principal s'il n'en existe aucun (sinon personne ne pourrait créer de comptes).
 * Son mot de passe n'est pas écrit dans le code : propriété app.admin.password
 * (ou variable d'environnement APP_ADMIN_PASSWORD).
 * Les données de démonstration complètes sont dans database/campusconnect.sql.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DataInitializer.class);

    private final UtilisateurService utilisateurService;
    private final UtilisateurRepository utilisateurRepository;
    private final String motDePasseAdmin;

    public DataInitializer(UtilisateurService utilisateurService,
                           UtilisateurRepository utilisateurRepository,
                           @Value("${app.admin.password:}") String motDePasseAdmin) {
        this.utilisateurService = utilisateurService;
        this.utilisateurRepository = utilisateurRepository;
        this.motDePasseAdmin = motDePasseAdmin;
    }

    @Override
    public void run(String... args) {
        if (utilisateurRepository.countByRoleGlobal(RoleGlobal.ADMIN) > 0) {
            return;
        }
        if (motDePasseAdmin.isBlank()) {
            LOG.warn("Aucun administrateur en base. Définissez APP_ADMIN_PASSWORD "
                    + "(ou app.admin.password) puis redémarrez pour créer admin@ensam.ma.");
            return;
        }
        utilisateurService.creerUtilisateur("Admin", "ENSAM", "admin@ensam.ma",
                motDePasseAdmin, RoleGlobal.ADMIN);
    }
}
