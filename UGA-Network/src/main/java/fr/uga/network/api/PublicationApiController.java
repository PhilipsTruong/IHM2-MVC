package fr.uga.network.api;

import fr.uga.network.config.AuthInterceptor;
import fr.uga.network.dto.ApiDtos.CommentaireDto;
import fr.uga.network.dto.ApiDtos.CommentaireRequete;
import fr.uga.network.dto.ApiDtos.LikeReponse;
import fr.uga.network.model.Publication;
import fr.uga.network.service.PublicationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * API JSON du fil d'actualité, appelée en JavaScript (Fetch) sans rechargement de page.
 *
 *  POST   /api/publications                    -> créer un post (multipart : texte, tag, image)
 *  POST   /api/publications/{id}/like          -> aimer / ne plus aimer
 *  POST   /api/publications/{id}/commentaires  -> commenter
 *  DELETE /api/publications/{id}               -> supprimer son post
 */
@RestController
@RequestMapping("/api/publications")
public class PublicationApiController {

    private final PublicationService publicationService;

    public PublicationApiController(PublicationService publicationService) {
        this.publicationService = publicationService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Long>> creer(@RequestParam(required = false) String contenu,
                                                   @RequestParam(required = false) String tag,
                                                   @RequestParam(required = false) MultipartFile image,
                                                   @SessionAttribute(AuthInterceptor.SESSION_UTILISATEUR_ID) Long moiId) {
        Publication pub = publicationService.creer(moiId, contenu, tag, image);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", pub.getId()));
    }

    @PostMapping("/{id}/like")
    public LikeReponse basculerLike(@PathVariable Long id,
                                    @SessionAttribute(AuthInterceptor.SESSION_UTILISATEUR_ID) Long moiId) {
        return publicationService.basculerLike(id, moiId);
    }

    @PostMapping("/{id}/commentaires")
    public CommentaireDto commenter(@PathVariable Long id,
                                    @RequestBody CommentaireRequete requete,
                                    @SessionAttribute(AuthInterceptor.SESSION_UTILISATEUR_ID) Long moiId) {
        return publicationService.commenter(id, moiId, requete.contenu());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id,
                                          @SessionAttribute(AuthInterceptor.SESSION_UTILISATEUR_ID) Long moiId) {
        publicationService.supprimer(id, moiId);
        return ResponseEntity.noContent().build();
    }
}
