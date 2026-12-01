package fr.uga.network.config;

import fr.uga.network.repository.UtilisateurRepository;
import fr.uga.network.service.MessageService;
import fr.uga.network.service.NotificationService;
import jakarta.servlet.http.HttpSession;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Ajoute à TOUTES les vues les informations nécessaires à la barre de navigation :
 *  - "moi" : l'utilisateur connecté
 *  - "nbMessagesNonLus" et "nbNotificationsNonLues" : pastilles rouges
 *
 * Limité au package "controller" (les vues) : les contrôleurs REST du package "api" n'en ont pas besoin.
 */
@ControllerAdvice(basePackages = "fr.uga.network.controller")
public class GlobalModelAttributes {

    private final UtilisateurRepository utilisateurRepository;
    private final MessageService messageService;
    private final NotificationService notificationService;

    public GlobalModelAttributes(UtilisateurRepository utilisateurRepository,
                                 MessageService messageService,
                                 NotificationService notificationService) {
        this.utilisateurRepository = utilisateurRepository;
        this.messageService = messageService;
        this.notificationService = notificationService;
    }

    @ModelAttribute
    public void ajouterInfosNavigation(HttpSession session, Model model) {
        Object id = session.getAttribute(AuthInterceptor.SESSION_UTILISATEUR_ID);
        if (!(id instanceof Long utilisateurId)) {
            return; // visiteur non connecté (pages login / inscription)
        }
        utilisateurRepository.findById(utilisateurId).ifPresent(moi -> {
            model.addAttribute("moi", moi);
            model.addAttribute("nbMessagesNonLus", messageService.nbNonLus(utilisateurId));
            model.addAttribute("nbNotificationsNonLues", notificationService.nbNonLues(utilisateurId));
        });
    }
}
