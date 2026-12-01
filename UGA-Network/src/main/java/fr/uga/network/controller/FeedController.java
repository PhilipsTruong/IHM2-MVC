package fr.uga.network.controller;

import fr.uga.network.config.AuthInterceptor;
import fr.uga.network.model.Utilisateur;
import fr.uga.network.service.PublicationService;
import fr.uga.network.service.UtilisateurService;
import fr.uga.network.util.Referentiel;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;

/**
 * Fil d'actualité (T2) : page complète + fragment HTML d'une publication.
 */
@Controller
public class FeedController {

    private final PublicationService publicationService;
    private final UtilisateurService utilisateurService;
    private final Referentiel referentiel;

    public FeedController(PublicationService publicationService,
                          UtilisateurService utilisateurService,
                          Referentiel referentiel) {
        this.publicationService = publicationService;
        this.utilisateurService = utilisateurService;
        this.referentiel = referentiel;
    }

    @GetMapping("/feed")
    public String fil(@RequestParam(required = false) String tag,
                      @SessionAttribute(AuthInterceptor.SESSION_UTILISATEUR_ID) Long moiId,
                      Model model) {
        String tagActif = referentiel.normaliserTag(tag);
        Utilisateur moi = utilisateurService.trouver(moiId);

        model.addAttribute("tagActif", tagActif);
        model.addAttribute("publications", publicationService.listerFil(tagActif));
        model.addAttribute("suggestions", utilisateurService.suggestions(moi));
        model.addAttribute("nbPublicationsMoi", publicationService.compterPublicationsDe(moiId));
        return "feed";
    }

    /**
     * Renvoie uniquement le HTML de la carte d'une publication.
     * Appelé en JavaScript juste après la création d'un post : la carte est ainsi générée
     * par le MÊME template que le reste du fil (cohérence visuelle garantie).
     */
    @GetMapping("/feed/publications/{id}/carte")
    public String cartePublication(@PathVariable Long id, Model model) {
        model.addAttribute("pub", publicationService.trouver(id));
        return "fragments/publication :: carte";
    }
}
