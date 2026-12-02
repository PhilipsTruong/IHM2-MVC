# UGA Network — Prototype IHM2 (Master IC2A · UGA)

Réseau social professionnel et universitaire pour les étudiants et anciens diplômés de l'Université Grenoble Alpes.
Spring Boot 3.5 · Spring MVC · Spring Data JPA · H2 · Thymeleaf · Bootstrap 5 · JavaScript Vanilla (Fetch API).

---

## 1. Lancement

Prérequis : **JDK 17 ou plus récent** (`java -version`). Maven n'est pas nécessaire : le wrapper `mvnw` le télécharge.
Une connexion Internet est nécessaire au premier lancement (dépendances Maven) et pour Bootstrap (CDN).

```bash
# Windows (PowerShell ou cmd), depuis le dossier uga-network
.\mvnw.cmd spring-boot:run

# macOS / Linux
./mvnw spring-boot:run
```

Puis ouvrir **http://localhost:8080** (redirige vers la page de connexion).

Autres commandes utiles :

```bash
.\mvnw.cmd test             # lance les tests (contexte + scénario de recherche)
.\mvnw.cmd clean package    # produit target/uga-network-1.0.0.jar
java -jar target/uga-network-1.0.0.jar
```

Depuis VS Code / IntelliJ : ouvrir le dossier `uga-network` puis lancer `UgaNetworkApplication.main()`.

**Console H2** : http://localhost:8080/h2-console — JDBC URL `jdbc:h2:mem:uganetwork`, utilisateur `sa`, mot de passe vide.
La base est en mémoire : elle est recréée (avec le jeu de démonstration) à chaque démarrage.

## 2. Comptes de démonstration (mot de passe : `1234`)

La page de connexion propose aussi une **connexion rapide en 1 clic**.

| Compte | Statut | Parcours | Intérêt pour la démo |
|---|---|---|---|
| lea.moreau@etu.univ-grenoble-alpes.fr | Étudiante M2 | Informatique 2026, IHM/IA, Mme Martin | **1 message non lu** + 1 notification à la connexion |
| lucas.bernard@etu.univ-grenoble-alpes.fr | Étudiant M2 | WIC 2026, IHM, M. Dupont | Auteur de l'événement BDE (affiche + QR code) |
| emma.rousseau@etu.univ-grenoble-alpes.fr | Étudiante M1 | Informatique 2027, IHM/Sécurité, M. Marc | |
| thomas.dubois@alumni.univ-grenoble-alpes.fr | Ancien diplômé | Informatique 2023, M. Dupont — Capgemini | Offre de stage Java/Spring |
| sarah.nguyen@alumni.univ-grenoble-alpes.fr | Ancienne diplômée | Informatique 2023, M. Dupont — STMicroelectronics | |
| karim.benali@alumni.univ-grenoble-alpes.fr | Ancien diplômé | Informatique 2023, M. Marc — Orange | |

## 3. Scénarios de validation (soutenance)

1. **Recherche ciblée (T3)** — Réseau UGA → Filière *Informatique*, Année *2023*, Professeur *M. Dupont* → **2 profil(s) trouvé(s)** (Thomas, Sarah). Avec *M. Marc* → 1 profil (Karim). Avec *MIAGE* + *2010* → encart « Aucun profil… » + bouton **Réinitialiser les filtres**.
2. **Messagerie (T4)** — Profil de Thomas → *Envoyer un message* → Entrée envoie, le champ se vide. Ouvrir un 2ᵉ navigateur (ou une fenêtre privée) connecté en Thomas : la pastille rouge apparaît (≤ 15 s) et la réponse s'affiche chez Léa (≤ 4 s).
3. **J'aime / Commentaires (T2)** — sur l'événement BDE : le cœur se remplit et le compteur change sans rechargement ; un commentaire s'ajoute immédiatement et l'auteur reçoit une notification (cloche).
4. **Inscription adaptative (T1.1)** — `/register` : « Étudiant actuel » affiche *Année d'étude en cours* ; « Ancien diplômé » affiche *Entreprise* et *Poste*. Validation → page de connexion avec message vert.
5. **Édition du profil (T1.2)** — en Thomas : *Éditer le profil* → changer le poste, ajouter « Développement Spring Boot » → toast *Enregistrement fait avec succès*. Vider le nom → message rouge sous le champ, sauvegarde bloquée.
6. **Suppression (T5.2)** — menu `…` (visible uniquement sur ses propres posts) → modale de confirmation → le post disparaît. Le serveur refuse (403) la suppression du post d'un autre.
7. **Post multimédia (T5.1)** — texte + tag + image : le post apparaît en tête du fil. Un PDF ou une image > 5 Mo est refusé avec une alerte explicite (contrôle client **et** serveur).

## 4. Architecture MVC

```
uga-network/
├── pom.xml
├── mvnw, mvnw.cmd, .mvn/wrapper/         (wrapper Maven)
├── uploads/                              (créé au démarrage : images envoyées)
└── src/
    ├── main/java/fr/uga/network/
    │   ├── UgaNetworkApplication.java
    │   ├── model/          ← MODÈLE : entités JPA
    │   │   ├── Utilisateur, ParcoursAcademique, Publication, Interaction, MessagePrive
    │   │   ├── Notification  (complément : « système de notifications » demandé par le sujet)
    │   │   └── Statut, TypeInteraction (enums)
    │   ├── repository/     ← accès aux données (Spring Data JPA)
    │   ├── service/        ← logique métier (validation, droits, notifications)
    │   │   ├── UtilisateurService, PublicationService, MessageService
    │   │   └── NotificationService, FichierService
    │   ├── controller/     ← CONTRÔLEURS de pages (@Controller → templates Thymeleaf)
    │   │   └── AuthController, FeedController, ProfilController, ReseauController, MessageController
    │   ├── api/            ← CONTRÔLEURS REST (@RestController → JSON pour Fetch)
    │   │   └── PublicationApiController, MessageApiController, NotificationApiController, ApiExceptionHandler
    │   ├── dto/            ← formulaires (InscriptionForm, ProfilForm, RechercheForm) et objets JSON
    │   ├── config/         ← AuthInterceptor (session), WebConfig, GlobalModelAttributes, DataInitializer
    │   ├── exception/      ← exceptions métier (404, 403, fichier invalide)
    │   └── util/           ← Referentiel (listes déroulantes), DateAffichage, MotDePasseUtil
    ├── main/resources/
    │   ├── application.properties
    │   ├── templates/      ← VUES Thymeleaf
    │   │   ├── login, register, feed, profil, profil-edit, reseau, messages, error
    │   │   └── fragments/  layout (head, navbar, avatar…), publication (carte + modale), reseau-resultats
    │   └── static/
    │       ├── css/style.css
    │       ├── js/         app.js (commun), feed.js, register.js, reseau.js, messages.js, profil-edit.js
    │       └── img/        favicon + affiche de démonstration (QR code factice)
    └── test/java/fr/uga/network/UgaNetworkApplicationTests.java
```

Choix notables :
- Les entités ne sont jamais renvoyées en JSON : l'API expose des DTO (`ApiDtos`).
- Après une publication ou une recherche, le JavaScript récupère un **fragment Thymeleaf** (`/feed/publications/{id}/carte`, `/reseau/resultats`) : une seule source de vérité pour le rendu, donc une cohérence visuelle garantie.
- Authentification simplifiée par `HttpSession` + `AuthInterceptor` (pas de Spring Security, comme demandé). Les mots de passe sont tout de même hachés (PBKDF2, JDK).

## 5. Critères de Bastien & Scapin appliqués

| Critère | Mise en œuvre |
|---|---|
| Compatibilité | Vocabulaire universitaire (Filière, Promo, Anciens diplômés, Stage) ; navbar fixe, profil à gauche, fil au centre |
| Guidage / Incitation | Astérisques `*`, placeholders « Ex : M. Dupont », formats `PNG, JPG, WEBP - Max 5 Mo`, libellé de l'année adapté au statut, aide tant que le statut n'est pas choisi |
| Contrôle explicite | Modale de confirmation avant suppression (focus sur « Annuler ») ; bouton « Annuler » sur l'édition du profil |
| Gestion des erreurs | Listes déroulantes, vérification de l'image avant upload, messages rouges sous les champs expliquant comment corriger |
| Homogénéité | Fragments communs (navbar, avatar, carte de publication), une seule feuille de style, action principale en orange corail toujours au même endroit |
| Charge de travail | Interface aérée, toasts non bloquants, touche Entrée pour rechercher / commenter / envoyer, connexion rapide en 1 clic |
| Adaptabilité | Inscription adaptative ; suggestions différentes pour un étudiant (anciens à contacter) et un ancien (étudiants à accompagner) |
| Feedback immédiat | J'aime, commentaires, messages et nouveaux posts affichés sans rechargement ; pastilles rouges rafraîchies automatiquement |
