package fr.uga.network.repository;

import fr.uga.network.model.Publication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PublicationRepository extends JpaRepository<Publication, Long> {

    /** Fil complet, du plus récent au plus ancien. */
    List<Publication> findAllByOrderByDateCreationDesc();

    /** Fil filtré par tag (ex : "#Stage"). */
    List<Publication> findByTagOrderByDateCreationDesc(String tag);

    List<Publication> findByAuteurIdOrderByDateCreationDesc(Long auteurId);

    long countByAuteurId(Long auteurId);
}
