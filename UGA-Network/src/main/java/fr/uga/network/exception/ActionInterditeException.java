package fr.uga.network.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** Levée quand un utilisateur tente une action sur un contenu qui ne lui appartient pas (HTTP 403). */
@ResponseStatus(HttpStatus.FORBIDDEN)
public class ActionInterditeException extends RuntimeException {

    public ActionInterditeException(String message) {
        super(message);
    }
}
