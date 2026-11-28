package ma.ensam.campusconnect.repositories;

import ma.ensam.campusconnect.entities.Utilisateur;
import ma.ensam.campusconnect.enums.RoleGlobal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    boolean existsByEmail(String email);

    Optional<Utilisateur> findByEmail(String email);

    List<Utilisateur> findByRoleGlobalOrderByNomAscPrenomAsc(RoleGlobal roleGlobal);

    List<Utilisateur> findAllByOrderByRoleGlobalAscNomAscPrenomAsc();

    long countByRoleGlobal(RoleGlobal roleGlobal);
}
