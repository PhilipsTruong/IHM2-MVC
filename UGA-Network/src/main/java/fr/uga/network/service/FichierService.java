package fr.uga.network.service;

import fr.uga.network.exception.FichierInvalideException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Enregistrement des images envoyées (posts et photos de profil) dans le dossier local "uploads/".
 * Le dossier est servi statiquement par Spring à l'adresse /uploads/** (voir WebConfig).
 *
 * Contrôle côté serveur (le même contrôle est fait côté client en JavaScript) :
 *  - formats acceptés : JPG, PNG, WEBP (extension + type MIME + signature réelle du fichier)
 *  - taille maximale : 5 Mo
 */
@Service
public class FichierService {

    /** Extension autorisée -> type MIME correspondant. */
    private static final Map<String, String> FORMATS = Map.of(
            "jpg", "image/jpeg",
            "jpeg", "image/jpeg",
            "png", "image/png",
            "webp", "image/webp");

    private final Path dossier;
    private final long tailleMax;

    public FichierService(@Value("${app.upload.dir:uploads}") String dossierUpload,
                          @Value("${app.upload.max-octets:5242880}") long tailleMax) throws IOException {
        this.dossier = Paths.get(dossierUpload).toAbsolutePath().normalize();
        this.tailleMax = tailleMax;
        Files.createDirectories(this.dossier);
    }

    /**
     * Vérifie l'image. Lève FichierInvalideException avec un message explicite
     * (ce qui s'est passé + comment corriger) si elle n'est pas acceptable.
     */
    public void valider(MultipartFile fichier) {
        if (fichier == null || fichier.isEmpty()) {
            throw new FichierInvalideException("Le fichier sélectionné est vide. Choisissez une autre image.");
        }
        String extension = extension(fichier.getOriginalFilename());
        String typeAttendu = FORMATS.get(extension);
        if (typeAttendu == null || !typeAttendu.equals(fichier.getContentType()) || !signatureValide(fichier, extension)) {
            throw new FichierInvalideException("Format de fichier non supporté. Choisissez une image JPG, PNG ou WEBP.");
        }
        if (fichier.getSize() > tailleMax) {
            double mo = fichier.getSize() / (1024.0 * 1024.0);
            throw new FichierInvalideException(String.format(Locale.FRANCE,
                    "Image trop volumineuse (%.1f Mo). La taille maximale est de 5 Mo : compressez-la ou choisissez-en une autre.", mo));
        }
    }

    /** Valide puis enregistre l'image ; renvoie son URL publique (ex : "/uploads/1a2b....png"). */
    public String enregistrerImage(MultipartFile fichier) {
        valider(fichier);
        String nom = UUID.randomUUID() + "." + extension(fichier.getOriginalFilename());
        try (InputStream in = fichier.getInputStream()) {
            Files.copy(in, dossier.resolve(nom), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new FichierInvalideException("L’image n’a pas pu être enregistrée. Réessayez dans un instant.");
        }
        return "/uploads/" + nom;
    }

    /** Supprime une image précédemment envoyée (ignore les images de démonstration). */
    public void supprimer(String url) {
        if (url == null || !url.startsWith("/uploads/")) {
            return;
        }
        Path fichier = dossier.resolve(url.substring("/uploads/".length())).normalize();
        if (!fichier.startsWith(dossier)) {
            return; // sécurité : jamais en dehors du dossier uploads
        }
        try {
            Files.deleteIfExists(fichier);
        } catch (IOException ignored) {
            // la suppression du fichier n'est pas bloquante
        }
    }

    private static String extension(String nomFichier) {
        if (nomFichier == null || !nomFichier.contains(".")) {
            return "";
        }
        return nomFichier.substring(nomFichier.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }

    /** Vérifie les premiers octets du fichier : un PDF renommé en .png est refusé. */
    private static boolean signatureValide(MultipartFile fichier, String extension) {
        byte[] entete = new byte[12];
        try (InputStream in = fichier.getInputStream()) {
            int lus = in.readNBytes(entete, 0, entete.length);
            if (lus < 12) {
                return false;
            }
        } catch (IOException e) {
            return false;
        }
        return switch (extension) {
            case "jpg", "jpeg" -> (entete[0] & 0xFF) == 0xFF && (entete[1] & 0xFF) == 0xD8 && (entete[2] & 0xFF) == 0xFF;
            case "png" -> (entete[0] & 0xFF) == 0x89 && entete[1] == 'P' && entete[2] == 'N' && entete[3] == 'G';
            case "webp" -> entete[0] == 'R' && entete[1] == 'I' && entete[2] == 'F' && entete[3] == 'F'
                    && entete[8] == 'W' && entete[9] == 'E' && entete[10] == 'B' && entete[11] == 'P';
            default -> false;
        };
    }
}
