package fr.uga.network.config;

import fr.uga.network.model.Interaction;
import fr.uga.network.model.MessagePrive;
import fr.uga.network.model.Notification;
import fr.uga.network.model.ParcoursAcademique;
import fr.uga.network.model.Publication;
import fr.uga.network.model.Statut;
import fr.uga.network.model.TypeInteraction;
import fr.uga.network.model.Utilisateur;
import fr.uga.network.repository.MessagePriveRepository;
import fr.uga.network.repository.NotificationRepository;
import fr.uga.network.repository.PublicationRepository;
import fr.uga.network.repository.UtilisateurRepository;
import fr.uga.network.util.MotDePasseUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Jeu de données de démonstration chargé au démarrage dans la base H2.
 * Tous les comptes ont le mot de passe "1234".
 *
 * Scénarios de test prévus :
 *  - Recherche "Informatique + 2023 + M. Dupont" -> 2 anciens (Thomas, Sarah)
 *  - Recherche "Informatique + 2023 + M. Marc"   -> 1 ancien (Karim)
 *  - Connexion avec Léa : 1 message non lu (pastille rouge) + 1 notification
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DataInitializer.class);
    private static final String MOT_DE_PASSE_DEMO = "1234";

    private final UtilisateurRepository utilisateurRepository;
    private final PublicationRepository publicationRepository;
    private final MessagePriveRepository messageRepository;
    private final NotificationRepository notificationRepository;

    public DataInitializer(UtilisateurRepository utilisateurRepository,
                           PublicationRepository publicationRepository,
                           MessagePriveRepository messageRepository,
                           NotificationRepository notificationRepository) {
        this.utilisateurRepository = utilisateurRepository;
        this.publicationRepository = publicationRepository;
        this.messageRepository = messageRepository;
        this.notificationRepository = notificationRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (utilisateurRepository.count() > 0) {
            return; // déjà initialisée
        }
        LocalDateTime maintenant = LocalDateTime.now();

        // ------------------------------------------------------------------
        // 1. Utilisateurs : 3 étudiants actuels + 3 anciens diplômés
        // ------------------------------------------------------------------
        Utilisateur lea = etudiant("Moreau", "Léa", "lea.moreau@etu.univ-grenoble-alpes.fr",
                "Étudiante en M2 Informatique, passionnée d’IHM et d’accessibilité. "
                        + "Je cherche un stage de fin d’études en développement front-end / UX à partir de février 2027.",
                "Java, Spring Boot, Angular, Figma, Accessibilité",
                new ParcoursAcademique("Informatique", 2026, "IHM, IA", "Mme Martin", "M2"));

        Utilisateur lucas = etudiant("Bernard", "Lucas", "lucas.bernard@etu.univ-grenoble-alpes.fr",
                "M2 WIC et responsable événements du BDE IC2A. Toujours partant pour organiser des rencontres avec les anciens !",
                "HTML/CSS, JavaScript, Vue.js, Gestion d’événements",
                new ParcoursAcademique("WIC", 2026, "IHM", "M. Dupont", "M2"));

        Utilisateur emma = etudiant("Rousseau", "Emma", "emma.rousseau@etu.univ-grenoble-alpes.fr",
                "En M1 Informatique, je m’intéresse à la sécurité des interfaces web. À la recherche d’un stage de M1.",
                "Python, Java, Sécurité web",
                new ParcoursAcademique("Informatique", 2027, "IHM, Sécurité", "M. Marc", "M1"));

        Utilisateur thomas = ancien("Dubois", "Thomas", "thomas.dubois@alumni.univ-grenoble-alpes.fr",
                "Diplômé du Master Informatique en 2023. Je suis ravi d’aider les étudiants à préparer leur entrée dans le monde professionnel (CV, entretiens).",
                "Java, Spring Boot, Angular, Docker, Mentorat",
                "Capgemini", "Développeur Full-Stack Java",
                new ParcoursAcademique("Informatique", 2023, "IHM, Génie logiciel", "M. Dupont", null));

        Utilisateur sarah = ancien("Nguyen", "Sarah", "sarah.nguyen@alumni.univ-grenoble-alpes.fr",
                "Ingénieure logiciel embarqué. Je partage régulièrement les offres de stage de STMicroelectronics Crolles.",
                "C, Python, Linux embarqué, IA embarquée",
                "STMicroelectronics", "Ingénieure logiciel embarqué",
                new ParcoursAcademique("Informatique", 2023, "IA, Sécurité", "M. Dupont", null));

        Utilisateur karim = ancien("Benali", "Karim", "karim.benali@alumni.univ-grenoble-alpes.fr",
                "Chef de projet cybersécurité chez Orange. Disponible pour échanger sur les métiers de la sécurité.",
                "Cybersécurité, Réseaux, Gestion de projet",
                "Orange", "Chef de projet Cybersécurité",
                new ParcoursAcademique("Informatique", 2023, "Réseaux, Sécurité", "M. Marc", null));

        utilisateurRepository.save(lea);
        utilisateurRepository.save(lucas);
        utilisateurRepository.save(emma);
        utilisateurRepository.save(thomas);
        utilisateurRepository.save(sarah);
        utilisateurRepository.save(karim);

        // ------------------------------------------------------------------
        // 2. Publications avec likes et commentaires
        // ------------------------------------------------------------------
        Publication stage = publication(thomas, "#Stage", null, maintenant.minusDays(3),
                "🚀 Capgemini Grenoble recrute 2 stagiaires de M2 pour 6 mois à partir de février 2027 : "
                        + "développement d’une application Java 17 / Spring Boot / Angular pour un client du secteur de l’énergie. "
                        + "Télétravail partiel possible. Envoyez-moi un message privé avec votre CV, je le transmets directement à l’équipe RH !");
        like(stage, lea, maintenant.minusDays(3).plusHours(1));
        like(stage, emma, maintenant.minusDays(2));
        like(stage, karim, maintenant.minusDays(2));
        commentaire(stage, lea, "Super opportunité ! Je vous envoie mon CV en message privé.", maintenant.minusDays(3).plusHours(2));
        commentaire(stage, emma, "Est-ce que c’est aussi ouvert aux M1 pour un stage de 3 mois ?", maintenant.minusDays(2).plusHours(3));
        commentaire(stage, thomas, "Pas cette fois Emma, mais je relaie dès qu’on a une offre M1 !", maintenant.minusDays(2).plusHours(4));

        Publication conference = publication(karim, "#InfoUGA", null, maintenant.minusDays(2),
                "📢 Conférence « Les métiers de la cybersécurité » mardi 8 décembre à 18h, amphithéâtre Weil (campus de Saint-Martin-d’Hères). "
                        + "Je viendrai présenter mon parcours, de la promo 2023 jusqu’à Orange. Venez avec vos questions !");
        like(conference, emma, maintenant.minusDays(2).plusHours(2));
        like(conference, lucas, maintenant.minusDays(1));

        Publication soiree = publication(lucas, "#Événement", "/img/demo/affiche-soiree-bde.svg", maintenant.minusDays(1),
                "🎉 Soirée d’intégration du BDE IC2A jeudi 10 décembre à partir de 20h à la salle EVE ! "
                        + "Au programme : blind test, food trucks et rencontre avec les anciens diplômés. "
                        + "Billetterie en ligne : scannez le QR code de l’affiche (places limitées).");
        like(soiree, lea, maintenant.minusHours(20));
        like(soiree, emma, maintenant.minusHours(18));
        like(soiree, sarah, maintenant.minusHours(10));
        like(soiree, thomas, maintenant.minusHours(9));
        commentaire(soiree, sarah, "Ça me rappelle de bons souvenirs ! Je passerai avec quelques anciens de la promo 2023.", maintenant.minusHours(10));

        Publication conseil = publication(lea, "#Conseil", null, maintenant.minusHours(5),
                "Question aux anciens : je dois choisir mes options du prochain semestre et j’hésite entre approfondir l’IHM ou l’IA. "
                        + "Laquelle vous a été la plus utile en entreprise ? Merci d’avance 🙏");
        like(conseil, lucas, maintenant.minusHours(4));
        commentaire(conseil, karim, "Les deux se complètent ! Regarde surtout quels projets tu pourras mettre dans ton portfolio.", maintenant.minusHours(3));
        commentaire(conseil, thomas, "L’IHM sans hésiter si tu vises le front-end : on me demande des maquettes et des tests utilisateurs chaque semaine.", maintenant.minusHours(2));

        publicationRepository.save(stage);
        publicationRepository.save(conference);
        publicationRepository.save(soiree);
        publicationRepository.save(conseil);

        // ------------------------------------------------------------------
        // 3. Conversation privée Léa <-> Thomas (dernier message NON LU par Léa)
        // ------------------------------------------------------------------
        message(lea, thomas, "Bonjour Thomas, je suis en M2 Informatique option IHM. J’ai vu votre offre chez Capgemini : "
                + "auriez-vous quelques minutes pour relire mon CV ?", maintenant.minusDays(2), true);
        message(thomas, lea, "Bonjour Léa, avec plaisir ! Envoyez-le-moi, je vous fais un retour d’ici vendredi.", maintenant.minusDays(2).plusHours(1), true);
        message(lea, thomas, "Merci beaucoup ! Je vous l’envoie ce soir.", maintenant.minusDays(2).plusHours(2), true);
        message(thomas, lea, "CV bien reçu 👍 Pensez à mettre en avant votre projet Spring Boot en premier, c’est ce que les recruteurs regardent.",
                maintenant.minusMinutes(45), false);

        // ------------------------------------------------------------------
        // 4. Notifications
        // ------------------------------------------------------------------
        notification(lea, "Thomas Dubois a commenté votre publication : « L’IHM sans hésiter si tu vises le… »",
                "/feed#post-" + conseil.getId(), maintenant.minusHours(2), false);
        notification(lea, "Lucas Bernard aime votre publication.", "/feed#post-" + conseil.getId(), maintenant.minusHours(4), true);
        notification(thomas, "Léa Moreau a commenté votre publication : « Super opportunité ! Je vous envoie… »",
                "/feed#post-" + stage.getId(), maintenant.minusDays(3).plusHours(2), true);

        LOG.info("Jeu de démonstration UGA Network chargé : 6 utilisateurs (mot de passe 1234), 4 publications, 1 conversation.");
    }

    // ------------------------------------------------------------------
    // Méthodes utilitaires
    // ------------------------------------------------------------------

    private Utilisateur etudiant(String nom, String prenom, String email, String bio, String competences,
                                 ParcoursAcademique parcours) {
        Utilisateur u = base(nom, prenom, email, bio, competences, Statut.ETUDIANT);
        u.setParcours(parcours);
        return u;
    }

    private Utilisateur ancien(String nom, String prenom, String email, String bio, String competences,
                               String entreprise, String poste, ParcoursAcademique parcours) {
        Utilisateur u = base(nom, prenom, email, bio, competences, Statut.ANCIEN_DIPLOME);
        u.setEntrepriseActuelle(entreprise);
        u.setPosteActuel(poste);
        u.setParcours(parcours);
        return u;
    }

    private Utilisateur base(String nom, String prenom, String email, String bio, String competences, Statut statut) {
        Utilisateur u = new Utilisateur();
        u.setNom(nom);
        u.setPrenom(prenom);
        u.setEmail(email);
        u.setMotDePasse(MotDePasseUtil.hacher(MOT_DE_PASSE_DEMO));
        u.setStatut(statut);
        u.setBio(bio);
        u.setCompetences(competences);
        return u;
    }

    private Publication publication(Utilisateur auteur, String tag, String image, LocalDateTime date, String contenu) {
        Publication p = new Publication(auteur, contenu, tag, image);
        p.setDateCreation(date);
        return p;
    }

    private void like(Publication p, Utilisateur u, LocalDateTime date) {
        Interaction i = new Interaction(p, u, TypeInteraction.LIKE, null);
        i.setDateCreation(date);
        p.getInteractions().add(i);
    }

    private void commentaire(Publication p, Utilisateur u, String texte, LocalDateTime date) {
        Interaction i = new Interaction(p, u, TypeInteraction.COMMENT, texte);
        i.setDateCreation(date);
        p.getInteractions().add(i);
    }

    private void message(Utilisateur de, Utilisateur a, String texte, LocalDateTime date, boolean lu) {
        MessagePrive m = new MessagePrive(de, a, texte);
        m.setDateEnvoi(date);
        m.setLu(lu);
        messageRepository.save(m);
    }

    private void notification(Utilisateur destinataire, String texte, String lien, LocalDateTime date, boolean lue) {
        Notification n = new Notification(destinataire, texte, lien);
        n.setDateCreation(date);
        n.setLue(lue);
        notificationRepository.save(n);
    }
}
