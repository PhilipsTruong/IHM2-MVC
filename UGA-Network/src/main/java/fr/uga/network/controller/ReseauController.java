package fr.uga.network.controller;

import fr.uga.network.config.AuthInterceptor;
import fr.uga.network.dto.RechercheForm;
import fr.uga.network.service.UtilisateurService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.SessionAttribute;

/**
 * Recherche multicritères "Réseau UGA" (T3 - fonctionnalité phare).
 */
@Controller
public class ReseauController {

    private final UtilisateurService utilisateurService;

    public ReseauController(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    /** Page complète (fonctionne aussi sans JavaScript : le formulaire recharge la page). */
    @GetMapping("/reseau")
    public String page(@ModelAttribute("recherche") RechercheForm recherche,
                       @SessionAttribute(AuthInterceptor.SESSION_UTILISATEUR_ID) Long moiId,
                       Model model) {
        model.addAttribute("profils", utilisateurService.rechercher(recherche, moiId));
        model.addAttribute("professeurs", utilisateurService.professeursConnus());
        return "reseau";
    }

    /**
     * Uniquement la zone des résultats (fragment HTML).
     * Appelé en JavaScript (Fetch) : la liste se met à jour sans recharger toute la page.
     */
    @GetMapping("/reseau/resultats")
    public String resultats(@ModelAttribute("recherche") RechercheForm recherche,
                            @SessionAttribute(AuthInterceptor.SESSION_UTILISATEUR_ID) Long moiId,
                            Model model) {
        model.addAttribute("profils", utilisateurService.rechercher(recherche, moiId));
        return "fragments/reseau-resultats :: resultats";
    }
}
