package fr.uga.network.dto;

/**
 * Critères du panneau de filtres du "Réseau UGA" (T3). Tous les champs sont facultatifs.
 */
public class RechercheForm {

    /** Mot-clé libre : nom, compétence, entreprise ou poste. */
    private String q;
    private String filiere;
    private Integer annee;
    private String option;
    private String professeur;
    /** "" (tous), "ETUDIANT" ou "ANCIEN_DIPLOME". */
    private String statut;

    /** Vrai si au moins un critère est renseigné. */
    public boolean isActive() {
        return nonVide(q) || nonVide(filiere) || annee != null || nonVide(option)
                || nonVide(professeur) || nonVide(statut);
    }

    private static boolean nonVide(String s) {
        return s != null && !s.isBlank();
    }

    public String getQ() { return q; }
    public void setQ(String q) { this.q = q; }

    public String getFiliere() { return filiere; }
    public void setFiliere(String filiere) { this.filiere = filiere; }

    public Integer getAnnee() { return annee; }
    public void setAnnee(Integer annee) { this.annee = annee; }

    public String getOption() { return option; }
    public void setOption(String option) { this.option = option; }

    public String getProfesseur() { return professeur; }
    public void setProfesseur(String professeur) { this.professeur = professeur; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
}
