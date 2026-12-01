package fr.uga.network.exception;

/** Levée quand une image envoyée a un format non accepté ou dépasse 5 Mo. */
public class FichierInvalideException extends RuntimeException {

    public FichierInvalideException(String message) {
        super(message);
    }
}
