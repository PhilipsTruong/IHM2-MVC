package fr.uga.network.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.util.Arrays;
import java.util.List;

/**
 * Membre du réseau UGA Network (étudiant actuel ou ancien diplômé).
 */
@Entity
@Table(name = "utilisateur")
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nom;

    @Column(nullable = false, length = 80)
    private String prenom;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    /** Mot de passe haché (voir MotDePasseUtil) : jamais stocké en clair. */
    @Column(nullable = false)
    private String motDePasse;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Statut statut;

    /** URL de la photo de profil (null = avatar avec initiales). */
    private String avatarUrl;

    @Column(length = 1000)
    private String bio;

    /** Renseigné pour les anciens diplômés. */
    private String entrepriseActuelle;

    /** Renseigné pour les anciens diplômés. */
    private String posteActuel;

    /** Compétences séparées par des virgules, ex : "Java, Spring Boot, Figma". */
    @Column(length = 1000)
    private String competences;

    /** Parcours académique UGA (côté "inverse" de la relation 1-1). */
    @OneToOne(mappedBy = "utilisateur", cascade = CascadeType.ALL, orphanRemoval = true)
    private ParcoursAcademique parcours;

    public Utilisateur() {
    }

    // ------------------------------------------------------------------
    // Méthodes utilitaires utilisées par les vues Thymeleaf
    // ------------------------------------------------------------------

    /** Ex : "Léa Moreau" */
    public String getNomComplet() {
        return prenom + " " + nom;
    }

    /** Ex : "LM" (affiché quand il n'y a pas de photo). */
    public String getInitiales() {
        String p = (prenom == null || prenom.isBlank()) ? "" : prenom.substring(0, 1);
        String n = (nom == null || nom.isBlank()) ? "" : nom.substring(0, 1);
        return (p + n).toUpperCase();
    }

    public boolean isAncien() {
        return statut == Statut.ANCIEN_DIPLOME;
    }

    public boolean isEtudiant() {
        return statut == Statut.ETUDIANT;
    }

    /** Liste des compétences nettoyée (sans espaces ni éléments vides). */
    public List<String> getListeCompetences() {
        if (competences == null || competences.isBlank()) {
            return List.of();
        }
        return Arrays.stream(competences.split(","))
                .map(String::trim)
                .filter(c -> !c.isEmpty())
                .toList();
    }

    /**
     * Ligne de description courte affichée sous le nom.
     * Ancien : "Développeur Java chez Capgemini" ; Étudiant : "M2 Informatique · Promo 2026".
     */
    public String getSousTitre() {
        if (isAncien()) {
            if (posteActuel != null && !posteActuel.isBlank() && entrepriseActuelle != null && !entrepriseActuelle.isBlank()) {
                return posteActuel + " chez " + entrepriseActuelle;
            }
            return parcours != null
                    ? "Ancien diplômé " + parcours.getFiliere() + " · Promo " + parcours.getAnneePromotion()
                    : "Ancien diplômé";
        }
        if (parcours == null) {
            return "Étudiant UGA";
        }
        String niveau = parcours.getNiveauEtude() != null ? parcours.getNiveauEtude() + " " : "";
        return niveau + parcours.getFiliere() + " · Promo " + parcours.getAnneePromotion();
    }

    /** Lie le parcours à l'utilisateur des deux côtés de la relation. */
    public void setParcours(ParcoursAcademique parcours) {
        this.parcours = parcours;
        if (parcours != null) {
            parcours.setUtilisateur(this);
        }
    }

    // ------------------------------------------------------------------
    // Getters / Setters
    // ------------------------------------------------------------------

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }

    public Statut getStatut() { return statut; }
    public void setStatut(Statut statut) { this.statut = statut; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public String getEntrepriseActuelle() { return entrepriseActuelle; }
    public void setEntrepriseActuelle(String entrepriseActuelle) { this.entrepriseActuelle = entrepriseActuelle; }

    public String getPosteActuel() { return posteActuel; }
    public void setPosteActuel(String posteActuel) { this.posteActuel = posteActuel; }

    public String getCompetences() { return competences; }
    public void setCompetences(String competences) { this.competences = competences; }

    public ParcoursAcademique getParcours() { return parcours; }
}
