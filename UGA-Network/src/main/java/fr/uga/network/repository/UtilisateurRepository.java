package fr.uga.network.repository;

import fr.uga.network.model.Statut;
import fr.uga.network.model.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    Optional<Utilisateur> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    /** Comptes affichés en "connexion rapide" sur la page de login (jeu de démonstration). */
    List<Utilisateur> findTop6ByOrderByIdAsc();

    List<Utilisateur> findByStatutAndIdNot(Statut statut, Long id);

    /** Membres d'un statut donné dans une filière donnée (suggestions du fil d'actualité). */
    @Query("""
            SELECT u FROM ParcoursAcademique p JOIN p.utilisateur u
            WHERE u.statut = :statut AND p.filiere = :filiere AND u.id <> :exclureId
            ORDER BY u.nom
            """)
    List<Utilisateur> findParStatutEtFiliere(@Param("statut") Statut statut,
                                             @Param("filiere") String filiere,
                                             @Param("exclureId") Long exclureId);

    /**
     * Recherche multicritères du "Réseau UGA" (T3).
     * Chaque critère est facultatif : s'il vaut null, il est ignoré.
     * Les paramètres de type "LIKE" sont déjà préparés par le service (ex : "%dupont%").
     */
    @Query("""
            SELECT u FROM ParcoursAcademique p JOIN p.utilisateur u
            WHERE u.id <> :moiId
              AND (:filiere IS NULL OR p.filiere = :filiere)
              AND (:annee IS NULL OR p.anneePromotion = :annee)
              AND (:option IS NULL OR LOWER(p.optionsSuivies) LIKE :option)
              AND (:professeur IS NULL OR LOWER(p.professeurReferent) LIKE :professeur)
              AND (:statut IS NULL OR u.statut = :statut)
              AND (:motCle IS NULL
                   OR LOWER(CONCAT(u.prenom, ' ', u.nom)) LIKE :motCle
                   OR LOWER(u.competences) LIKE :motCle
                   OR LOWER(u.entrepriseActuelle) LIKE :motCle
                   OR LOWER(u.posteActuel) LIKE :motCle)
            ORDER BY u.nom, u.prenom
            """)
    List<Utilisateur> rechercher(@Param("moiId") Long moiId,
                                 @Param("filiere") String filiere,
                                 @Param("annee") Integer annee,
                                 @Param("option") String option,
                                 @Param("professeur") String professeur,
                                 @Param("statut") Statut statut,
                                 @Param("motCle") String motCle);
}
