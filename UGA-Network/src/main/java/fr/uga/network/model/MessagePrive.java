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
 * Message privé échangé entre deux membres.
 */
@Entity
@Table(name = "message_prive")
public class MessagePrive {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "emetteur_id", nullable = false)
    private Utilisateur emetteur;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recepteur_id", nullable = false)
    private Utilisateur recepteur;

    @Column(nullable = false, length = 2000)
    private String contenu;

    @Column(nullable = false)
    private LocalDateTime dateEnvoi;

    /** Faux tant que le destinataire n'a pas ouvert la conversation. */
    @Column(nullable = false)
    private boolean lu = false;

    public MessagePrive() {
    }

    public MessagePrive(Utilisateur emetteur, Utilisateur recepteur, String contenu) {
        this.emetteur = emetteur;
        this.recepteur = recepteur;
        this.contenu = contenu;
        this.dateEnvoi = LocalDateTime.now();
        this.lu = false;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Utilisateur getEmetteur() { return emetteur; }
    public void setEmetteur(Utilisateur emetteur) { this.emetteur = emetteur; }

    public Utilisateur getRecepteur() { return recepteur; }
    public void setRecepteur(Utilisateur recepteur) { this.recepteur = recepteur; }

    public String getContenu() { return contenu; }
    public void setContenu(String contenu) { this.contenu = contenu; }

    public LocalDateTime getDateEnvoi() { return dateEnvoi; }
    public void setDateEnvoi(LocalDateTime dateEnvoi) { this.dateEnvoi = dateEnvoi; }

    public boolean isLu() { return lu; }
    public void setLu(boolean lu) { this.lu = lu; }
}
