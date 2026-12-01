package fr.uga.network.service;

import fr.uga.network.dto.ApiDtos.NotificationDto;
import fr.uga.network.model.Notification;
import fr.uga.network.model.Utilisateur;
import fr.uga.network.repository.NotificationRepository;
import fr.uga.network.util.DateAffichage;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Notifications (cloche de la barre de navigation) : nouveaux likes et commentaires.
 */
@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final DateAffichage dates;

    public NotificationService(NotificationRepository notificationRepository, DateAffichage dates) {
        this.notificationRepository = notificationRepository;
        this.dates = dates;
    }

    @Transactional
    public void notifier(Utilisateur destinataire, String texte, String lien) {
        notificationRepository.save(new Notification(destinataire, texte, lien));
    }

    @Transactional(readOnly = true)
    public List<NotificationDto> dernieres(Long utilisateurId) {
        return notificationRepository.findTop10ByDestinataireIdOrderByDateCreationDesc(utilisateurId).stream()
                .map(n -> new NotificationDto(n.getId(), n.getTexte(), n.getLien(), n.isLue(),
                        dates.relative(n.getDateCreation())))
                .toList();
    }

    @Transactional(readOnly = true)
    public long nbNonLues(Long utilisateurId) {
        return notificationRepository.countByDestinataireIdAndLueFalse(utilisateurId);
    }

    @Transactional
    public void toutMarquerCommeLu(Long utilisateurId) {
        notificationRepository.findByDestinataireIdAndLueFalse(utilisateurId).forEach(n -> n.setLue(true));
    }
}
