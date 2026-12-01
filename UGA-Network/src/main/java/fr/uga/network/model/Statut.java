package fr.uga.network.model;

/**
 * Statut d'un membre du réseau. Le libellé est le texte affiché dans l'interface
 * (vocabulaire universitaire - critère de Compatibilité).
 */
public enum Statut {
    ETUDIANT("Étudiant actuel"),
    ANCIEN_DIPLOME("Ancien diplômé");

    private final String libelle;

    Statut(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
