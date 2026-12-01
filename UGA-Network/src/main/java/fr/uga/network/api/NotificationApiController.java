package fr.uga.network.api;

import fr.uga.network.config.AuthInterceptor;
import fr.uga.network.dto.ApiDtos.CompteursDto;
import fr.uga.network.dto.ApiDtos.NotificationDto;
import fr.uga.network.service.MessageService;
import fr.uga.network.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

import java.util.List;

/**
 * API JSON des notifications et des pastilles de la barre de navigation.
 *
 *  GET  /api/notifications          -> 10 dernières notifications
 *  POST /api/notifications/lues     -> tout marquer comme lu
 *  GET  /api/notifications/compteurs -> nombres affichés dans les pastilles rouges
 */
@RestController
@RequestMapping("/api/notifications")
public class NotificationApiController {

    private final NotificationService notificationService;
    private final MessageService messageService;

    public NotificationApiController(NotificationService notificationService, MessageService messageService) {
        this.notificationService = notificationService;
        this.messageService = messageService;
    }

    @GetMapping
    public List<NotificationDto> dernieres(@SessionAttribute(AuthInterceptor.SESSION_UTILISATEUR_ID) Long moiId) {
        return notificationService.dernieres(moiId);
    }

    @PostMapping("/lues")
    public ResponseEntity<Void> toutLire(@SessionAttribute(AuthInterceptor.SESSION_UTILISATEUR_ID) Long moiId) {
        notificationService.toutMarquerCommeLu(moiId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/compteurs")
    public CompteursDto compteurs(@SessionAttribute(AuthInterceptor.SESSION_UTILISATEUR_ID) Long moiId) {
        return new CompteursDto(messageService.nbNonLus(moiId), notificationService.nbNonLues(moiId));
    }
}
