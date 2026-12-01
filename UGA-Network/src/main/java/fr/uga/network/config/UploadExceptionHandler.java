package fr.uga.network.config;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.Map;

/**
 * Filet de sécurité : fichier plus gros que la limite technique de Spring (20 Mo).
 * Les fichiers entre 5 et 20 Mo sont refusés plus finement par FichierService,
 * et le JavaScript bloque l'envoi avant même l'upload.
 */
@ControllerAdvice
public class UploadExceptionHandler {

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Map<String, String>> fichierTropGros() {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("erreur", "Image trop volumineuse. La taille maximale est de 5 Mo : compressez-la ou choisissez-en une autre."));
    }
}
