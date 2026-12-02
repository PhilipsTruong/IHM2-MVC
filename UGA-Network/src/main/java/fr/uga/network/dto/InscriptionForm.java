package fr.uga.network.dto;

import fr.uga.network.model.Statut;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

/**
 * Données saisies dans le formulaire d'inscription (T1.1).
 * Les messages d'erreur expliquent comment corriger, sans culpabiliser l'utilisateur.
 * Les champs propres à chaque statut sont vérifiés dans AuthController.
 */
public class InscriptionForm {

    @NotBlank(message = "Ce champ est requis. Indiquez votre nom.")
    @Size(max = 80, message = "80 caractères maximum.")
    private String nom;

    @NotBlank(message = "Ce champ est requis. Indiquez votre prénom.")
    @Size(max = 80, message = "80 caractères maximum.")
    private String prenom;

    @NotBlank(message = "Ce champ est requis. Indiquez votre adresse email.")
    @Email(message = "Le format de l’adresse semble incorrect. Exemple : prenom.nom@etu.univ-grenoble-alpes.fr")
    private String email;

    @NotBlank(message = "Ce champ est requis. Choisissez un mot de passe.")
    @Size(min = 4, message = "Votre mot de passe doit contenir au moins 4 caractères.")
    private String motDePasse;

    @NotNull(message = "Indiquez si vous êtes étudiant actuel ou ancien diplômé.")
    private Statut statut;

    @NotBlank(message = "Choisissez votre filière dans la liste.")
    private String filiere;

    @NotNull(message = "Choisissez votre année de promotion dans la liste.")
    private Integer anneePromotion;

    @NotEmpty(message = "Sélectionnez au moins une option suivie.")
    private List<String> options = new ArrayList<>();

    @NotBlank(message = "Choisissez votre professeur référent dans la liste.")
    private String professeurReferent;

    // --- Champs spécifiques "Étudiant actuel" ---
    private String niveauEtude;

    // --- Champs spécifiques "Ancien diplômé" ---
    @Size(max = 120, message = "120 caractères maximum.")
    private String entrepriseActuelle;

    @Size(max = 120, message = "120 caractères maximum.")
    private String posteActuel;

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

    public String getFiliere() { return filiere; }
    public void setFiliere(String filiere) { this.filiere = filiere; }

    public Integer getAnneePromotion() { return anneePromotion; }
    public void setAnneePromotion(Integer anneePromotion) { this.anneePromotion = anneePromotion; }

    public List<String> getOptions() { return options; }
    public void setOptions(List<String> options) { this.options = options; }

    public String getProfesseurReferent() { return professeurReferent; }
    public void setProfesseurReferent(String professeurReferent) { this.professeurReferent = professeurReferent; }

    public String getNiveauEtude() { return niveauEtude; }
    public void setNiveauEtude(String niveauEtude) { this.niveauEtude = niveauEtude; }

    public String getEntrepriseActuelle() { return entrepriseActuelle; }
    public void setEntrepriseActuelle(String entrepriseActuelle) { this.entrepriseActuelle = entrepriseActuelle; }

    public String getPosteActuel() { return posteActuel; }
    public void setPosteActuel(String posteActuel) { this.posteActuel = posteActuel; }
}
