package fr.uga.network.dto;

import fr.uga.network.model.MessagePrive;
import fr.uga.network.model.Utilisateur;

/**
 * Une ligne de la colonne "Conversations" de la messagerie (T4).
 */
public class ConversationResume {

    private final Utilisateur interlocuteur;
    private final MessagePrive dernierMessage;
    private long nbNonLus;

    public ConversationResume(Utilisateur interlocuteur, MessagePrive dernierMessage) {
        this.interlocuteur = interlocuteur;
        this.dernierMessage = dernierMessage;
    }

    public void incrementerNonLus() {
        nbNonLus++;
    }

    /** Début du dernier message (aperçu dans la liste). */
    public String getApercu() {
        if (dernierMessage == null) {
            return "Nouvelle conversation";
        }
        String texte = dernierMessage.getContenu().replaceAll("\\s+", " ");
        return texte.length() > 60 ? texte.substring(0, 60) + "…" : texte;
    }

    public Utilisateur getInterlocuteur() { return interlocuteur; }

    public MessagePrive getDernierMessage() { return dernierMessage; }

    public long getNbNonLus() { return nbNonLus; }
}
