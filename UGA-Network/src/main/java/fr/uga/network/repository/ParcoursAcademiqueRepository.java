package fr.uga.network.repository;

import fr.uga.network.model.ParcoursAcademique;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ParcoursAcademiqueRepository extends JpaRepository<ParcoursAcademique, Long> {

    /** Professeurs référents déjà présents en base (autocomplétion de la recherche). */
    @Query("SELECT DISTINCT p.professeurReferent FROM ParcoursAcademique p ORDER BY p.professeurReferent")
    List<String> findProfesseursDistincts();
}
