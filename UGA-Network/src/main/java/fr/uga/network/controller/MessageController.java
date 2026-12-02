package fr.uga.network.controller;

import fr.uga.network.config.AuthInterceptor;
import fr.uga.network.dto.ConversationResume;
import fr.uga.network.model.Utilisateur;
import fr.uga.network.service.MessageService;
import fr.uga.network.service.UtilisateurService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.SessionAttribute;

import java.util.List;

/**
 * Page de la messagerie privée (T4) : conversations à gauche, discussion active à droite.
 * L'envoi des messages se fait en JavaScript via MessageApiController.
 */
@Controller
public class MessageController {

    private final MessageService messageService;
    private final UtilisateurService utilisateurService;

    public MessageController(MessageService messageService, UtilisateurService utilisateurService) {
        this.messageService = messageService;
        this.utilisateurService = utilisateurService;
    }

    /** Ouvre directement la conversation la plus récente (ou un écran vide s'il n'y en a pas). */
    @GetMapping("/messages")
    public String accueil(@SessionAttribute(AuthInterceptor.SESSION_UTILISATEUR_ID) Long moiId, Model model) {
        List<ConversationResume> conversations = messageService.conversations(moiId);
        if (!conversations.isEmpty()) {
            return "redirect:/messages/" + conversations.get(0).getInterlocuteur().getId();
        }
        model.addAttribute("conversations", conversations);
        return "messages";
    }

    @GetMapping("/messages/{autreId:\\d+}")
    public String conversation(@PathVariable Long autreId,
                               @SessionAttribute(AuthInterceptor.SESSION_UTILISATEUR_ID) Long moiId,
                               Model model) {
        if (autreId.equals(moiId)) {
            return "redirect:/messages";
        }
        Utilisateur interlocuteur = utilisateurService.trouver(autreId);

        // Ouvrir la conversation = lire les messages reçus
        messageService.marquerCommeLus(moiId, autreId);

        List<ConversationResume> conversations = messageService.conversations(moiId);
        boolean dejaDansLaListe = conversations.stream()
                .anyMatch(c -> c.getInterlocuteur().getId().equals(autreId));
        if (!dejaDansLaListe) {
            // Nouvelle conversation (bouton "Envoyer un message" d'un profil)
            conversations.add(0, new ConversationResume(interlocuteur, null));
        }

        model.addAttribute("conversations", conversations);
        model.addAttribute("interlocuteur", interlocuteur);
        model.addAttribute("messages", messageService.conversationAvec(moiId, autreId));
        // Le compteur a changé puisque l'on vient de lire des messages
        model.addAttribute("nbMessagesNonLus", messageService.nbNonLus(moiId));
        return "messages";
    }
}
