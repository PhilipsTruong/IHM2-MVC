package fr.uga.network.dto;

/**
 * Objets échangés en JSON avec le JavaScript (Fetch API).
 * On n'envoie jamais les entités JPA directement : on choisit précisément
 * les données exposées (pas de mot de passe, pas de boucle infinie de sérialisation).
 */
public final class ApiDtos {

    private ApiDtos() {
    }

    /** Corps de la requête "ajouter un commentaire". */
    public record CommentaireRequete(String contenu) {
    }

    /** Corps de la requête "envoyer un message". */
    public record MessageRequete(Long recepteurId, String contenu) {
    }

    /** Réponse après un clic sur "J'aime". */
    public record LikeReponse(boolean aime, long nbLikes) {
    }

    /** Commentaire renvoyé au navigateur pour être inséré sous la publication. */
    public record CommentaireDto(Long id, Long auteurId, String auteurNom, String auteurInitiales,
                                 String auteurAvatarUrl, boolean auteurAncien, String contenu,
                                 String date, long nbCommentaires) {
    }

    /** Message privé renvoyé au navigateur. */
    public record MessageDto(Long id, Long emetteurId, String contenu, String heure, boolean deMoi) {
    }

    /** Notification affichée dans le menu de la cloche. */
    public record NotificationDto(Long id, String texte, String lien, boolean lue, String date) {
    }

    /** Compteurs des pastilles de la barre de navigation. */
    public record CompteursDto(long messagesNonLus, long notificationsNonLues) {
    }
}
