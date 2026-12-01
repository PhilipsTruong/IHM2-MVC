package fr.uga.network.util;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.IntStream;

/**
 * Listes de valeurs fermées utilisées dans les listes déroulantes.
 * Proposer des choix plutôt que du texte libre évite les fautes de frappe
 * (critère "Gestion des erreurs - protection contre les erreurs").
 *
 * Accessible dans les templates Thymeleaf via : ${@referentiel.filieres}
 */
@Component("referentiel")
public class Referentiel {

    public static final List<String> FILIERES = List.of(
            "Informatique", "MIAGE", "WIC", "MIASHS", "Mathématiques appliquées");

    public static final List<String> OPTIONS = List.of(
            "IHM", "IA", "Sécurité", "Génie logiciel", "Data Science", "Réseaux");

    public static final List<String> PROFESSEURS = List.of(
            "M. Dupont", "Mme Martin", "M. Marc", "Mme Lefèvre", "M. Girard");

    public static final List<String> NIVEAUX = List.of("L3", "M1", "M2");

    public static final List<String> TAGS = List.of(
            "#Stage", "#Événement", "#Conseil", "#Entraide", "#InfoUGA", "#Actualité");

    public List<String> getFilieres() { return FILIERES; }

    public List<String> getOptions() { return OPTIONS; }

    public List<String> getProfesseurs() { return PROFESSEURS; }

    public List<String> getNiveaux() { return NIVEAUX; }

    public List<String> getTags() { return TAGS; }

    /** Années de promotion proposées, de la plus récente à la plus ancienne. */
    public List<Integer> getAnnees() {
        return IntStream.iterate(2030, a -> a >= 2010, a -> a - 1).boxed().toList();
    }

    /**
     * Transforme un tag reçu dans l'URL ("Stage" ou "#Stage") en tag officiel ("#Stage").
     * Renvoie null si le tag est vide ou inconnu.
     */
    public String normaliserTag(String tag) {
        if (tag == null || tag.isBlank()) {
            return null;
        }
        String t = tag.trim().startsWith("#") ? tag.trim() : "#" + tag.trim();
        return TAGS.contains(t) ? t : null;
    }
}
