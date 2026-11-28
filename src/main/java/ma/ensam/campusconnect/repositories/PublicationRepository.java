package ma.ensam.campusconnect.repositories;

import ma.ensam.campusconnect.entities.Publication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PublicationRepository extends JpaRepository<Publication, Long> {

    List<Publication> findAllByOrderByDateCreationDesc();

    List<Publication> findByClubIdOrderByDateCreationDesc(Long clubId);

    /** Publications de l'école (club_id vide). */
    List<Publication> findByClubIsNullOrderByDateCreationDesc();

    long countByClubId(Long clubId);

    void deleteByClubId(Long clubId);
}
