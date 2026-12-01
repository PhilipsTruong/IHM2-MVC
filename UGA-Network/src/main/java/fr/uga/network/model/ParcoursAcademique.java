package fr.uga.network.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.util.Arrays;
import java.util.List;

/**
 * Parcours académique d'un membre à l'UGA.
 * C'est cette entité qui porte la clé étrangère vers l'utilisateur (côté "propriétaire").
 */
@Entity
@Table(name = "parcours_academique")
public class ParcoursAcademique {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "utilisateur_id", nullable = false, unique = true)
    private Utilisateur utilisateur;

    /** Ex : "Informatique", "MIAGE", "WIC". */
    @Column(nullable = false, length = 80)
    private String filiere;

    /** Étudiant : année de fin prévue ; ancien : année d'obtention du diplôme. */
    @Column(nullable = false)
    private Integer anneePromotion;

    /** Options séparées par des virgules, ex : "IHM, IA". */
    @Column(nullable = false)
    private String optionsSuivies;

    /** Ex : "M. Dupont". */
    @Column(nullable = false, length = 80)
    private String professeurReferent;

    /** Année d'étude en cours (L3, M1, M2) - uniquement pour les étudiants actuels. */
    @Column(length = 5)
    private String niveauEtude;

    public ParcoursAcademique() {
    }

    public ParcoursAcademique(String filiere, Integer anneePromotion, String optionsSuivies,
                              String professeurReferent, String niveauEtude) {
        this.filiere = filiere;
        this.anneePromotion = anneePromotion;
        this.optionsSuivies = optionsSuivies;
        this.professeurReferent = professeurReferent;
        this.niveauEtude = niveauEtude;
    }

    /** Liste des options (pour l'affichage sous forme de badges). */
    public List<String> getListeOptions() {
        if (optionsSuivies == null || optionsSuivies.isBlank()) {
            return List.of();
        }
        return Arrays.stream(optionsSuivies.split(","))
                .map(String::trim)
                .filter(o -> !o.isEmpty())
                .toList();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Utilisateur getUtilisateur() { return utilisateur; }
    public void setUtilisateur(Utilisateur utilisateur) { this.utilisateur = utilisateur; }

    public String getFiliere() { return filiere; }
    public void setFiliere(String filiere) { this.filiere = filiere; }

    public Integer getAnneePromotion() { return anneePromotion; }
    public void setAnneePromotion(Integer anneePromotion) { this.anneePromotion = anneePromotion; }

    public String getOptionsSuivies() { return optionsSuivies; }
    public void setOptionsSuivies(String optionsSuivies) { this.optionsSuivies = optionsSuivies; }

    public String getProfesseurReferent() { return professeurReferent; }
    public void setProfesseurReferent(String professeurReferent) { this.professeurReferent = professeurReferent; }

    public String getNiveauEtude() { return niveauEtude; }
    public void setNiveauEtude(String niveauEtude) { this.niveauEtude = niveauEtude; }
}
