package fr.uga.network.controller;

import fr.uga.network.config.AuthInterceptor;
import fr.uga.network.dto.InscriptionForm;
import fr.uga.network.model.Statut;
import fr.uga.network.model.Utilisateur;
import fr.uga.network.service.UtilisateurService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

/**
 * Connexion, déconnexion et inscription (T1.1).
 */
@Controller
public class AuthController {

    private final UtilisateurService utilisateurService;

    public AuthController(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    @GetMapping("/")
    public String accueil(HttpSession session) {
        return session.getAttribute(AuthInterceptor.SESSION_UTILISATEUR_ID) != null ? "redirect:/feed" : "redirect:/login";
    }

    // ------------------------------------------------------------------
    // Connexion
    // ------------------------------------------------------------------

    @GetMapping("/login")
    public String pageConnexion(HttpSession session, Model model) {
        if (session.getAttribute(AuthInterceptor.SESSION_UTILISATEUR_ID) != null) {
            return "redirect:/feed"; // déjà connecté
        }
        model.addAttribute("comptesDemo", utilisateurService.comptesDemo());
        return "login";
    }

    @PostMapping("/login")
    public String connecter(@RequestParam String email,
                            @RequestParam String motDePasse,
                            HttpServletRequest request,
                            Model model) {
        Optional<Utilisateur> utilisateur = utilisateurService.authentifier(email, motDePasse);
        if (utilisateur.isEmpty()) {
            model.addAttribute("erreur", "Email ou mot de passe incorrect. Vérifiez votre saisie ou utilisez un compte de démonstration ci-dessous.");
            model.addAttribute("emailSaisi", email);
            model.addAttribute("comptesDemo", utilisateurService.comptesDemo());
            return "login";
        }
        HttpSession session = request.getSession();
        request.changeSessionId(); // bonne pratique : nouvel identifiant de session à la connexion
        session.setAttribute(AuthInterceptor.SESSION_UTILISATEUR_ID, utilisateur.get().getId());
        return "redirect:/feed";
    }

    @PostMapping("/logout")
    public String deconnecter(HttpSession session, RedirectAttributes redirect) {
        session.invalidate();
        redirect.addFlashAttribute("info", "Vous êtes déconnecté. À bientôt sur UGA Network !");
        return "redirect:/login";
    }

    // ------------------------------------------------------------------
    // Inscription adaptative
    // ------------------------------------------------------------------

    @GetMapping("/register")
    public String pageInscription(Model model) {
        model.addAttribute("form", new InscriptionForm());
        return "register";
    }

    @PostMapping("/register")
    public String inscrire(@Valid @ModelAttribute("form") InscriptionForm form,
                           BindingResult erreurs,
                           RedirectAttributes redirect) {

        // Champs obligatoires qui dépendent du statut choisi
        if (form.getStatut() == Statut.ETUDIANT && estVide(form.getNiveauEtude())) {
            erreurs.rejectValue("niveauEtude", "requis", "Indiquez votre année d’étude en cours (L3, M1 ou M2).");
        }
        if (form.getStatut() == Statut.ANCIEN_DIPLOME) {
            if (estVide(form.getEntrepriseActuelle())) {
                erreurs.rejectValue("entrepriseActuelle", "requis", "Ce champ est requis. Indiquez votre entreprise actuelle (ex : Capgemini).");
            }
            if (estVide(form.getPosteActuel())) {
                erreurs.rejectValue("posteActuel", "requis", "Ce champ est requis. Indiquez votre poste actuel (ex : Développeur Java).");
            }
        }
        if (!erreurs.hasFieldErrors("email") && utilisateurService.emailDejaUtilise(form.getEmail())) {
            erreurs.rejectValue("email", "existe", "Cette adresse email est déjà utilisée. Connectez-vous ou choisissez une autre adresse.");
        }

        if (erreurs.hasErrors()) {
            return "register"; // on réaffiche le formulaire avec les messages sous les champs
        }

        utilisateurService.inscrire(form);
        redirect.addFlashAttribute("succes", "Votre compte a bien été créé ! Vous pouvez maintenant vous connecter.");
        return "redirect:/login";
    }

    private static boolean estVide(String s) {
        return s == null || s.isBlank();
    }
}
