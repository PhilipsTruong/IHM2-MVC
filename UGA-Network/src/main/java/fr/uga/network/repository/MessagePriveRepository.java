package fr.uga.network.repository;

import fr.uga.network.model.MessagePrive;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MessagePriveRepository extends JpaRepository<MessagePrive, Long> {

    /** Tous les messages envoyés ou reçus par un utilisateur, du plus récent au plus ancien. */
    @Query("""
            SELECT m FROM MessagePrive m
            WHERE m.emetteur.id = :moiId OR m.recepteur.id = :moiId
            ORDER BY m.dateEnvoi DESC, m.id DESC
            """)
    List<MessagePrive> findTousPourUtilisateur(@Param("moiId") Long moiId);

    /** Conversation entre deux utilisateurs, dans l'ordre chronologique. */
    @Query("""
            SELECT m FROM MessagePrive m
            WHERE (m.emetteur.id = :a AND m.recepteur.id = :b)
               OR (m.emetteur.id = :b AND m.recepteur.id = :a)
            ORDER BY m.dateEnvoi ASC, m.id ASC
            """)
    List<MessagePrive> findConversation(@Param("a") Long a, @Param("b") Long b);

    /** Messages non lus reçus par "moi" de la part d'un interlocuteur précis. */
    List<MessagePrive> findByRecepteurIdAndEmetteurIdAndLuFalse(Long recepteurId, Long emetteurId);

    /** Nombre de messages non lus (pastille rouge de la barre de navigation). */
    long countByRecepteurIdAndLuFalse(Long recepteurId);
}
