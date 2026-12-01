package fr.uga.network.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Notification affichée dans la cloche de la barre de navigation
 * (ex : "Thomas Dubois a commenté votre publication").
 *
 * Entité complémentaire au modèle imposé : le sujet du projet demande
 * "un système permettant d'informer l'utilisateur des nouvelles interactions importantes".
 */
@Entity
@Table(name = "notification")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "destinataire_id", nullable = false)
    private Utilisateur destinataire;

    @Column(nullable = false, length = 300)
    private String texte;

    /** Lien ouvert au clic, ex : "/feed#post-3". */
    @Column(length = 200)
    private String lien;

    @Column(nullable = false)
    private boolean lue = false;

    @Column(nullable = false)
    private LocalDateTime dateCreation;

    public Notification() {
    }

    public Notification(Utilisateur destinataire, String texte, String lien) {
        this.destinataire = destinataire;
        this.texte = texte;
        this.lien = lien;
        this.dateCreation = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Utilisateur getDestinataire() { return destinataire; }
    public void setDestinataire(Utilisateur destinataire) { this.destinataire = destinataire; }

    public String getTexte() { return texte; }
    public void setTexte(String texte) { this.texte = texte; }

    public String getLien() { return lien; }
    public void setLien(String lien) { this.lien = lien; }

    public boolean isLue() { return lue; }
    public void setLue(boolean lue) { this.lue = lue; }

    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }
}
