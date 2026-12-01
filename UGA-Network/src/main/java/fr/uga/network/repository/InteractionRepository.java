package fr.uga.network.repository;

import fr.uga.network.model.Interaction;
import fr.uga.network.model.TypeInteraction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InteractionRepository extends JpaRepository<Interaction, Long> {

    /** Retrouve le "J'aime" d'un utilisateur sur une publication (s'il existe). */
    Optional<Interaction> findFirstByPublicationIdAndUtilisateurIdAndType(Long publicationId,
                                                                          Long utilisateurId,
                                                                          TypeInteraction type);
}
