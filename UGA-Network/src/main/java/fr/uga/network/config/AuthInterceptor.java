package fr.uga.network.config;

import fr.uga.network.repository.UtilisateurRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

/**
 * Authentification simplifiée (prototype, sans Spring Security) :
 * l'identifiant de l'utilisateur connecté est stocké dans la HttpSession.
 *
 * Cet intercepteur protège toutes les pages sauf celles exclues dans WebConfig
 * (login, inscription, ressources statiques...).
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    /** Nom de l'attribut de session qui contient l'id de l'utilisateur connecté. */
    public static final String SESSION_UTILISATEUR_ID = "utilisateurId";

    private final UtilisateurRepository utilisateurRepository;

    public AuthInterceptor(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        HttpSession session = request.getSession(false);
        Object id = session == null ? null : session.getAttribute(SESSION_UTILISATEUR_ID);

        if (id instanceof Long utilisateurId && utilisateurRepository.existsById(utilisateurId)) {
            return true; // connecté : on laisse passer
        }
        if (session != null) {
            session.removeAttribute(SESSION_UTILISATEUR_ID);
        }

        // Appel JavaScript (Fetch) : on répond en JSON plutôt que par une redirection
        if (request.getRequestURI().startsWith(request.getContextPath() + "/api/")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"erreur\":\"Votre session a expiré. Reconnectez-vous pour continuer.\"}");
            return false;
        }
        response.sendRedirect(request.getContextPath() + "/login");
        return false;
    }
}
