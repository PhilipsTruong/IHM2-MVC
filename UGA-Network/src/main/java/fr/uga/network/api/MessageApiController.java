package fr.uga.network.api;

import fr.uga.network.config.AuthInterceptor;
import fr.uga.network.dto.ApiDtos.MessageDto;
import fr.uga.network.dto.ApiDtos.MessageRequete;
import fr.uga.network.service.MessageService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

import java.util.List;

/**
 * API JSON de la messagerie.
 *
 *  POST /api/messages                       -> envoyer un message
 *  GET  /api/messages/{autreId}?apresId=12  -> nouveaux messages depuis le message n°12 (rafraîchissement)
 */
@RestController
@RequestMapping("/api/messages")
public class MessageApiController {

    private final MessageService messageService;

    public MessageApiController(MessageService messageService) {
        this.messageService = messageService;
    }

    @PostMapping
    public MessageDto envoyer(@RequestBody MessageRequete requete,
                              @SessionAttribute(AuthInterceptor.SESSION_UTILISATEUR_ID) Long moiId) {
        return messageService.envoyer(moiId, requete.recepteurId(), requete.contenu());
    }

    @GetMapping("/{autreId}")
    public List<MessageDto> nouveaux(@PathVariable Long autreId,
                                     @RequestParam(required = false) Long apresId,
                                     @SessionAttribute(AuthInterceptor.SESSION_UTILISATEUR_ID) Long moiId) {
        return messageService.nouveauxMessages(moiId, autreId, apresId);
    }
}
