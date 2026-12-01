package fr.uga.network.service;

import fr.uga.network.dto.ApiDtos.CommentaireDto;
import fr.uga.network.dto.ApiDtos.LikeReponse;
import fr.uga.network.exception.ActionInterditeException;
import fr.uga.network.exception.RessourceIntrouvableException;
import fr.uga.network.model.Interaction;
import fr.uga.network.model.Publication;
import fr.uga.network.model.TypeInteraction;
import fr.uga.network.model.Utilisateur;
import fr.uga.network.repository.InteractionRepository;
import fr.uga.network.repository.PublicationRepository;
import fr.uga.network.util.DateAffichage;
import fr.uga.network.util.Referentiel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

/**
 * Logique métier du fil d'actualité : publications, "J'aime" et commentaires (T2 et T5).
 */
@Service
public class PublicationService {

    private static final int LONGUEUR_MAX_POST = 3000;
    private static final int LONGUEUR_MAX_COMMENTAIRE = 1000;

    private final PublicationRepository publicationRepository;
    private final InteractionRepository interactionRepository;
    private final UtilisateurService utilisateurService;
    private final FichierService fichierService;
    private final NotificationService notificationService;
    private final Referentiel referentiel;
    private final DateAffichage dates;

    public PublicationService(PublicationRepository publicationRepository,
                              InteractionRepository interactionRepository,
                              UtilisateurService utilisateurService,
                              FichierService fichierService,
                              NotificationService notificationService,
                              Referentiel referentiel,
                              DateAffichage dates) {
        this.publicationRepository = publicationRepository;
        this.interactionRepository = interactionRepository;
        this.utilisateurService = utilisateurService;
        this.fichierService = fichierService;
        this.notificationService = notificationService;
        this.referentiel = referentiel;
        this.dates = dates;
    }

    // ------------------------------------------------------------------
    // T2.1 - Consultation
    // ------------------------------------------------------------------

    /** Fil chronologique (plus récent en premier), éventuellement filtré par tag. */
    @Transactional(readOnly = true)
    public List<Publication> listerFil(String tag) {
        return tag == null
                ? publicationRepository.findAllByOrderByDateCreationDesc()
                : publicationRepository.findByTagOrderByDateCreationDesc(tag);
    }

    @Transactional(readOnly = true)
    public List<Publication> publicationsDe(Long auteurId) {
        return publicationRepository.findByAuteurIdOrderByDateCreationDesc(auteurId);
    }

    @Transactional(readOnly = true)
    public long compterPublicationsDe(Long auteurId) {
        return publicationRepository.countByAuteurId(auteurId);
    }

    @Transactional(readOnly = true)
    public Publication trouver(Long id) {
        return publicationRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Cette publication n’existe plus."));
    }

    // ------------------------------------------------------------------
    // T5.1 - Publier un post (texte + tag + image facultative)
    // ------------------------------------------------------------------

    @Transactional
    public Publication creer(Long auteurId, String contenu, String tag, MultipartFile image) {
        String texte = contenu == null ? "" : contenu.trim();
        if (texte.isEmpty()) {
            throw new IllegalArgumentException("Rédigez le texte de votre publication avant de publier.");
        }
        if (texte.length() > LONGUEUR_MAX_POST) {
            throw new IllegalArgumentException("Votre publication dépasse " + LONGUEUR_MAX_POST + " caractères : raccourcissez-la un peu.");
        }
        String tagValide = referentiel.normaliserTag(tag);
        if (tagValide == null) {
            throw new IllegalArgumentException("Choisissez un tag (#Stage, #Événement…) pour aider les autres membres à trouver votre publication.");
        }

        String imageUrl = null;
        if (image != null && !image.isEmpty()) {
            imageUrl = fichierService.enregistrerImage(image); // lève FichierInvalideException si besoin
        }

        Utilisateur auteur = utilisateurService.trouver(auteurId);
        return publicationRepository.save(new Publication(auteur, texte, tagValide, imageUrl));
    }

    // ------------------------------------------------------------------
    // T5.2 - Supprimer une publication
    // ------------------------------------------------------------------

    @Transactional
    public void supprimer(Long publicationId, Long utilisateurId) {
        Publication pub = trouver(publicationId);
        // Vérification côté serveur : l'interface masque déjà le bouton, mais on ne fait jamais confiance au client.
        if (!pub.getAuteur().getId().equals(utilisateurId)) {
            throw new ActionInterditeException("Vous ne pouvez supprimer que vos propres publications.");
        }
        String image = pub.getImageUrl();
        publicationRepository.delete(pub); // likes et commentaires supprimés en cascade
        fichierService.supprimer(image);
    }

    // ------------------------------------------------------------------
    // T2.2 - "J'aime"
    // ------------------------------------------------------------------

    /** Ajoute le like s'il n'existe pas, le retire sinon. */
    @Transactional
    public LikeReponse basculerLike(Long publicationId, Long utilisateurId) {
        Publication pub = trouver(publicationId);
        Optional<Interaction> likeExistant = interactionRepository
                .findFirstByPublicationIdAndUtilisateurIdAndType(publicationId, utilisateurId, TypeInteraction.LIKE);

        boolean aime;
        if (likeExistant.isPresent()) {
            pub.getInteractions().remove(likeExistant.get()); // orphanRemoval => suppression en base
            aime = false;
        } else {
            Utilisateur moi = utilisateurService.trouver(utilisateurId);
            pub.getInteractions().add(new Interaction(pub, moi, TypeInteraction.LIKE, null));
            aime = true;
            if (!pub.getAuteur().getId().equals(utilisateurId)) {
                notificationService.notifier(pub.getAuteur(),
                        moi.getNomComplet() + " aime votre publication.",
                        "/feed#post-" + pub.getId());
            }
        }
        return new LikeReponse(aime, pub.getNbLikes());
    }

    // ------------------------------------------------------------------
    // T2.3 - Commentaires
    // ------------------------------------------------------------------

    @Transactional
    public CommentaireDto commenter(Long publicationId, Long utilisateurId, String contenu) {
        String texte = contenu == null ? "" : contenu.trim();
        if (texte.isEmpty()) {
            throw new IllegalArgumentException("Écrivez quelques mots avant de publier votre commentaire.");
        }
        if (texte.length() > LONGUEUR_MAX_COMMENTAIRE) {
            throw new IllegalArgumentException("Votre commentaire dépasse " + LONGUEUR_MAX_COMMENTAIRE + " caractères.");
        }

        Publication pub = trouver(publicationId);
        Utilisateur moi = utilisateurService.trouver(utilisateurId);
        Interaction commentaire = interactionRepository.save(new Interaction(pub, moi, TypeInteraction.COMMENT, texte));
        pub.getInteractions().add(commentaire);

        if (!pub.getAuteur().getId().equals(utilisateurId)) {
            String extrait = texte.length() > 40 ? texte.substring(0, 40) + "…" : texte;
            notificationService.notifier(pub.getAuteur(),
                    moi.getNomComplet() + " a commenté votre publication : « " + extrait + " »",
                    "/feed#post-" + pub.getId());
        }

        return new CommentaireDto(commentaire.getId(), moi.getId(), moi.getNomComplet(), moi.getInitiales(),
                moi.getAvatarUrl(), moi.isAncien(), texte, dates.relative(commentaire.getDateCreation()),
                pub.getNbCommentaires());
    }
}
