package fr.uga.network.service;

import fr.uga.network.dto.ApiDtos.MessageDto;
import fr.uga.network.dto.ConversationResume;
import fr.uga.network.model.MessagePrive;
import fr.uga.network.model.Utilisateur;
import fr.uga.network.repository.MessagePriveRepository;
import fr.uga.network.util.DateAffichage;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Logique métier de la messagerie privée (T4).
 */
@Service
public class MessageService {

    private static final int LONGUEUR_MAX = 2000;

    private final MessagePriveRepository messageRepository;
    private final UtilisateurService utilisateurService;
    private final DateAffichage dates;

    public MessageService(MessagePriveRepository messageRepository,
                          UtilisateurService utilisateurService,
                          DateAffichage dates) {
        this.messageRepository = messageRepository;
        this.utilisateurService = utilisateurService;
        this.dates = dates;
    }

    /** Nombre de messages non lus (pastille rouge). */
    @Transactional(readOnly = true)
    public long nbNonLus(Long moiId) {
        return messageRepository.countByRecepteurIdAndLuFalse(moiId);
    }

    /** Liste des conversations, la plus récente en premier. */
    @Transactional(readOnly = true)
    public List<ConversationResume> conversations(Long moiId) {
        Map<Long, ConversationResume> parInterlocuteur = new LinkedHashMap<>();
        for (MessagePrive m : messageRepository.findTousPourUtilisateur(moiId)) {
            boolean jeSuisEmetteur = m.getEmetteur().getId().equals(moiId);
            Utilisateur autre = jeSuisEmetteur ? m.getRecepteur() : m.getEmetteur();
            // Le premier message rencontré est le plus récent (tri décroissant)
            ConversationResume conv = parInterlocuteur.computeIfAbsent(autre.getId(),
                    id -> new ConversationResume(autre, m));
            if (!jeSuisEmetteur && !m.isLu()) {
                conv.incrementerNonLus();
            }
        }
        return new ArrayList<>(parInterlocuteur.values());
    }

    /** Messages échangés avec un interlocuteur (ordre chronologique). */
    @Transactional(readOnly = true)
    public List<MessagePrive> conversationAvec(Long moiId, Long autreId) {
        return messageRepository.findConversation(moiId, autreId);
    }

    /** Marque comme lus les messages reçus de cet interlocuteur. */
    @Transactional
    public void marquerCommeLus(Long moiId, Long autreId) {
        messageRepository.findByRecepteurIdAndEmetteurIdAndLuFalse(moiId, autreId).forEach(m -> m.setLu(true));
    }

    @Transactional
    public MessageDto envoyer(Long moiId, Long recepteurId, String contenu) {
        String texte = contenu == null ? "" : contenu.trim();
        if (texte.isEmpty()) {
            throw new IllegalArgumentException("Votre message est vide : écrivez quelques mots avant d’envoyer.");
        }
        if (texte.length() > LONGUEUR_MAX) {
            throw new IllegalArgumentException("Votre message dépasse " + LONGUEUR_MAX + " caractères : découpez-le en plusieurs messages.");
        }
        if (recepteurId == null || recepteurId.equals(moiId)) {
            throw new IllegalArgumentException("Choisissez un destinataire valide.");
        }
        Utilisateur moi = utilisateurService.trouver(moiId);
        Utilisateur destinataire = utilisateurService.trouver(recepteurId);

        MessagePrive message = messageRepository.save(new MessagePrive(moi, destinataire, texte));
        // En répondant, on a forcément lu les messages reçus de cette personne
        marquerCommeLus(moiId, recepteurId);
        return versDto(message, moiId);
    }

    /** Messages arrivés après un identifiant donné (rafraîchissement automatique de la conversation). */
    @Transactional
    public List<MessageDto> nouveauxMessages(Long moiId, Long autreId, Long apresId) {
        long seuil = apresId == null ? 0 : apresId;
        List<MessageDto> nouveaux = messageRepository.findConversation(moiId, autreId).stream()
                .filter(m -> m.getId() > seuil)
                .map(m -> versDto(m, moiId))
                .toList();
        if (!nouveaux.isEmpty()) {
            marquerCommeLus(moiId, autreId);
        }
        return nouveaux;
    }

    private MessageDto versDto(MessagePrive m, Long moiId) {
        return new MessageDto(m.getId(), m.getEmetteur().getId(), m.getContenu(),
                dates.complet(m.getDateEnvoi()), m.getEmetteur().getId().equals(moiId));
    }
}
