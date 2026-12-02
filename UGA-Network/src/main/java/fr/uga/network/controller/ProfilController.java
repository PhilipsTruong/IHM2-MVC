package fr.uga.network.controller;

import fr.uga.network.config.AuthInterceptor;
import fr.uga.network.dto.ProfilForm;
import fr.uga.network.exception.FichierInvalideException;
import fr.uga.network.model.Utilisateur;
import fr.uga.network.service.FichierService;
import fr.uga.network.service.PublicationService;
import fr.uga.network.service.UtilisateurService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Consultation et édition du profil (T1.2).
 */
@Controller
public class ProfilController {

    private final UtilisateurService utilisateurService;
    private final PublicationService publicationService;
    private final FichierService fichierService;

    public ProfilController(UtilisateurService utilisateurService,
                            PublicationService publicationService,
                            FichierService fichierService) {
        this.utilisateurService = utilisateurService;
        this.publicationService = publicationService;
        this.fichierService = fichierService;
    }

    /** Raccourci "Mon profil". */
    @GetMapping("/profil")
    public String monProfil(@SessionAttribute(AuthInterceptor.SESSION_UTILISATEUR_ID) Long moiId) {
        return "redirect:/profil/" + moiId;
    }

    @GetMapping("/profil/{id:\\d+}")
    public String afficher(@PathVariable Long id,
                           @SessionAttribute(AuthInterceptor.SESSION_UTILISATEUR_ID) Long moiId,
                           Model model) {
        model.addAttribute("profil", utilisateurService.trouver(id));
        model.addAttribute("estMoi", id.equals(moiId));
        model.addAttribute("publications", publicationService.publicationsDe(id));
        return "profil";
    }

    @GetMapping("/profil/edit")
    public String formulaireEdition(@SessionAttribute(AuthInterceptor.SESSION_UTILISATEUR_ID) Long moiId,
                                    Model model) {
        model.addAttribute("form", ProfilForm.depuis(utilisateurService.trouver(moiId)));
        return "profil-edit";
    }

    @PostMapping("/profil/edit")
    public String enregistrer(@Valid @ModelAttribute("form") ProfilForm form,
                              BindingResult erreurs,
                              @SessionAttribute(AuthInterceptor.SESSION_UTILISATEUR_ID) Long moiId,
                              RedirectAttributes redirect) {
        Utilisateur moi = utilisateurService.trouver(moiId);

        // Pour un ancien diplômé, l'entreprise et le poste sont obligatoires
        if (moi.isAncien()) {
            if (form.getEntrepriseActuelle() == null || form.getEntrepriseActuelle().isBlank()) {
                erreurs.rejectValue("entrepriseActuelle", "requis", "Ce champ est requis. Indiquez votre entreprise actuelle.");
            }
            if (form.getPosteActuel() == null || form.getPosteActuel().isBlank()) {
                erreurs.rejectValue("posteActuel", "requis", "Ce champ est requis. Indiquez votre poste actuel.");
            }
        }

        // Photo de profil facultative : même contrôle que pour les posts
        if (form.getAvatar() != null && !form.getAvatar().isEmpty()) {
            try {
                fichierService.valider(form.getAvatar());
            } catch (FichierInvalideException e) {
                erreurs.rejectValue("avatar", "invalide", e.getMessage());
            }
        }

        if (erreurs.hasErrors()) {
            return "profil-edit"; // sauvegarde bloquée, messages rouges sous les champs
        }

        utilisateurService.mettreAJourProfil(moiId, form);
        redirect.addFlashAttribute("toast", "Enregistrement fait avec succès");
        return "redirect:/profil/" + moiId;
    }
}
