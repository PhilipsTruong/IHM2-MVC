package fr.uga.network.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Publication du fil d'actualité (offre de stage, événement, conseil...).
 */
@Entity
@Table(name = "publication")
public class Publication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "auteur_id", nullable = false)
    private Utilisateur auteur;

    /** Texte long de la publication. */
    @Column(nullable = false, length = 5000)
    private String contenu;

    /** Image jointe (affiche d'événement, QR code de billetterie...) - facultative. */
    private String imageUrl;

    /** Ex : "#Stage", "#Événement". */
    @Column(nullable = false, length = 30)
    private String tag;

    @Column(nullable = false)
    private LocalDateTime dateCreation;

    /**
     * Likes et commentaires. cascade + orphanRemoval : supprimer la publication
     * supprime automatiquement toutes ses interactions en base.
     */
    @OneToMany(mappedBy = "publication", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dateCreation ASC")
    private List<Interaction> interactions = new ArrayList<>();

    public Publication() {
    }

    public Publication(Utilisateur auteur, String contenu, String tag, String imageUrl) {
        this.auteur = auteur;
        this.contenu = contenu;
        this.tag = tag;
        this.imageUrl = imageUrl;
        this.dateCreation = LocalDateTime.now();
    }

    // ------------------------------------------------------------------
    // Méthodes utilitaires pour les vues
    // ------------------------------------------------------------------

    public long getNbLikes() {
        return interactions.stream().filter(i -> i.getType() == TypeInteraction.LIKE).count();
    }

    public List<Interaction> getCommentaires() {
        return interactions.stream().filter(i -> i.getType() == TypeInteraction.COMMENT).toList();
    }

    public long getNbCommentaires() {
        return interactions.stream().filter(i -> i.getType() == TypeInteraction.COMMENT).count();
    }

    /** Vrai si l'utilisateur donné a déjà aimé la publication. */
    public boolean estAimePar(Long utilisateurId) {
        return interactions.stream().anyMatch(i -> i.getType() == TypeInteraction.LIKE
                && i.getUtilisateur().getId().equals(utilisateurId));
    }

    // ------------------------------------------------------------------
    // Getters / Setters
    // ------------------------------------------------------------------

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Utilisateur getAuteur() { return auteur; }
    public void setAuteur(Utilisateur auteur) { this.auteur = auteur; }

    public String getContenu() { return contenu; }
    public void setContenu(String contenu) { this.contenu = contenu; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getTag() { return tag; }
    public void setTag(String tag) { this.tag = tag; }

    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }

    public List<Interaction> getInteractions() { return interactions; }
}
