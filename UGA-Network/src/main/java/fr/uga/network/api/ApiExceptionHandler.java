package fr.uga.network.api;

import fr.uga.network.exception.ActionInterditeException;
import fr.uga.network.exception.FichierInvalideException;
import fr.uga.network.exception.RessourceIntrouvableException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

/**
 * Transforme les erreurs métier de l'API en réponses JSON {"erreur": "..."}.
 * Le JavaScript affiche ce message tel quel : il doit donc expliquer comment corriger le problème.
 */
@RestControllerAdvice(basePackages = "fr.uga.network.api")
public class ApiExceptionHandler {

    @ExceptionHandler({FichierInvalideException.class, IllegalArgumentException.class})
    public ResponseEntity<Map<String, String>> requeteInvalide(RuntimeException e) {
        return erreur(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> corpsIllisible() {
        return erreur(HttpStatus.BAD_REQUEST, "La requête envoyée est incomplète. Rechargez la page et réessayez.");
    }

    @ExceptionHandler(ActionInterditeException.class)
    public ResponseEntity<Map<String, String>> interdit(ActionInterditeException e) {
        return erreur(HttpStatus.FORBIDDEN, e.getMessage());
    }

    @ExceptionHandler(RessourceIntrouvableException.class)
    public ResponseEntity<Map<String, String>> introuvable(RessourceIntrouvableException e) {
        return erreur(HttpStatus.NOT_FOUND, e.getMessage());
    }

    private static ResponseEntity<Map<String, String>> erreur(HttpStatus statut, String message) {
        return ResponseEntity.status(statut).body(Map.of("erreur", message));
    }
}
