package ma.ensam.campusconnect.repositories;

import ma.ensam.campusconnect.entities.Club;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClubRepository extends JpaRepository<Club, Long> {

    boolean existsByNom(String nom);

    boolean existsByNomAndIdNot(String nom, Long id);

    List<Club> findByActifTrueOrderByNomAsc();

    List<Club> findAllByOrderByNomAsc();
}
