package fr.uga.network.dto;

import fr.uga.network.model.Utilisateur;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

/**
 * Données du formulaire "Éditer le profil" (T1.2).
 */
public class ProfilForm {

    @NotBlank(message = "Ce champ est requis. Indiquez votre nom.")
    @Size(max = 80, message = "80 caractères maximum.")
    private String nom;

    @NotBlank(message = "Ce champ est requis. Indiquez votre prénom.")
    @Size(max = 80, message = "80 caractères maximum.")
    private String prenom;

    @Size(max = 500, message = "Votre bio est un peu longue : 500 caractères maximum.")
    private String bio;

    /** Obligatoire pour les anciens diplômés (vérifié dans ProfilController). */
    @Size(max = 120, message = "120 caractères maximum.")
    private String entrepriseActuelle;

    /** Obligatoire pour les anciens diplômés (vérifié dans ProfilController). */
    @Size(max = 120, message = "120 caractères maximum.")
    private String posteActuel;

    /** Compétences séparées par des virgules. */
    @Size(max = 1000, message = "Trop de compétences : 1000 caractères maximum.")
    private String competences;

    /** Nouvelle photo de profil (facultative). */
    private MultipartFile avatar;

    public ProfilForm() {
    }

    /** Pré-remplit le formulaire avec les données actuelles de l'utilisateur. */
    public static ProfilForm depuis(Utilisateur u) {
        ProfilForm f = new ProfilForm();
        f.nom = u.getNom();
        f.prenom = u.getPrenom();
        f.bio = u.getBio();
        f.entrepriseActuelle = u.getEntrepriseActuelle();
        f.posteActuel = u.getPosteActuel();
        f.competences = u.getCompetences();
        return f;
    }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public String getEntrepriseActuelle() { return entrepriseActuelle; }
    public void setEntrepriseActuelle(String entrepriseActuelle) { this.entrepriseActuelle = entrepriseActuelle; }

    public String getPosteActuel() { return posteActuel; }
    public void setPosteActuel(String posteActuel) { this.posteActuel = posteActuel; }

    public String getCompetences() { return competences; }
    public void setCompetences(String competences) { this.competences = competences; }

    public MultipartFile getAvatar() { return avatar; }
    public void setAvatar(MultipartFile avatar) { this.avatar = avatar; }
}
