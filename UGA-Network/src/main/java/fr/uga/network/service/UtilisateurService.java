package fr.uga.network.service;

import fr.uga.network.dto.InscriptionForm;
import fr.uga.network.dto.ProfilForm;
import fr.uga.network.dto.RechercheForm;
import fr.uga.network.exception.RessourceIntrouvableException;
import fr.uga.network.model.ParcoursAcademique;
import fr.uga.network.model.Statut;
import fr.uga.network.model.Utilisateur;
import fr.uga.network.repository.ParcoursAcademiqueRepository;
import fr.uga.network.repository.UtilisateurRepository;
import fr.uga.network.util.MotDePasseUtil;
import fr.uga.network.util.Referentiel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Logique métier liée aux membres : inscription, connexion, profil et recherche (T1 et T3).
 */
@Service
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final ParcoursAcademiqueRepository parcoursRepository;
    private final FichierService fichierService;

    public UtilisateurService(UtilisateurRepository utilisateurRepository,
                              ParcoursAcademiqueRepository parcoursRepository,
                              FichierService fichierService) {
        this.utilisateurRepository = utilisateurRepository;
        this.parcoursRepository = parcoursRepository;
        this.fichierService = fichierService;
    }

    // ------------------------------------------------------------------
    // T1.1 - Inscription et connexion
    // ------------------------------------------------------------------

    public boolean emailDejaUtilise(String email) {
        return email != null && utilisateurRepository.existsByEmailIgnoreCase(email.trim());
    }

    @Transactional
    public Utilisateur inscrire(InscriptionForm form) {
        Utilisateur u = new Utilisateur();
        u.setNom(form.getNom().trim());
        u.setPrenom(form.getPrenom().trim());
        u.setEmail(form.getEmail().trim().toLowerCase(Locale.ROOT));
        u.setMotDePasse(MotDePasseUtil.hacher(form.getMotDePasse()));
        u.setStatut(form.getStatut());

        if (form.getStatut() == Statut.ANCIEN_DIPLOME) {
            u.setEntrepriseActuelle(form.getEntrepriseActuelle().trim());
            u.setPosteActuel(form.getPosteActuel().trim());
        }

        String niveau = form.getStatut() == Statut.ETUDIANT ? form.getNiveauEtude() : null;
        ParcoursAcademique parcours = new ParcoursAcademique(
                form.getFiliere(),
                form.getAnneePromotion(),
                String.join(", ", form.getOptions()),
                form.getProfesseurReferent(),
                niveau);
        u.setParcours(parcours);

        return utilisateurRepository.save(u); // le parcours est enregistré en cascade
    }

    /** Renvoie l'utilisateur si l'email et le mot de passe correspondent. */
    @Transactional(readOnly = true)
    public Optional<Utilisateur> authentifier(String email, String motDePasse) {
        if (email == null || motDePasse == null) {
            return Optional.empty();
        }
        return utilisateurRepository.findByEmailIgnoreCase(email.trim())
                .filter(u -> MotDePasseUtil.verifier(motDePasse, u.getMotDePasse()));
    }

    @Transactional(readOnly = true)
    public List<Utilisateur> comptesDemo() {
        return utilisateurRepository.findTop6ByOrderByIdAsc();
    }

    // ------------------------------------------------------------------
    // T1.2 - Profil
    // ------------------------------------------------------------------

    @Transactional(readOnly = true)
    public Utilisateur trouver(Long id) {
        return utilisateurRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Ce profil n’existe pas ou a été supprimé."));
    }

    @Transactional
    public Utilisateur mettreAJourProfil(Long utilisateurId, ProfilForm form) {
        Utilisateur u = trouver(utilisateurId);
        u.setNom(form.getNom().trim());
        u.setPrenom(form.getPrenom().trim());
        u.setBio(nettoyer(form.getBio()));
        u.setCompetences(normaliserCompetences(form.getCompetences()));

        if (u.isAncien()) {
            u.setEntrepriseActuelle(nettoyer(form.getEntrepriseActuelle()));
            u.setPosteActuel(nettoyer(form.getPosteActuel()));
        }

        if (form.getAvatar() != null && !form.getAvatar().isEmpty()) {
            String ancienAvatar = u.getAvatarUrl();
            u.setAvatarUrl(fichierService.enregistrerImage(form.getAvatar()));
            fichierService.supprimer(ancienAvatar);
        }
        return u; // modifications enregistrées automatiquement à la fin de la transaction
    }

    /** "java,  Spring Boot,java" -> "java, Spring Boot" (sans doublons ni éléments vides). */
    private static String normaliserCompetences(String brut) {
        if (brut == null || brut.isBlank()) {
            return null;
        }
        Set<String> uniques = new LinkedHashSet<>();
        Arrays.stream(brut.split(","))
                .map(String::trim)
                .filter(c -> !c.isEmpty())
                .forEach(c -> {
                    boolean dejaPresent = uniques.stream().anyMatch(x -> x.equalsIgnoreCase(c));
                    if (!dejaPresent) {
                        uniques.add(c);
                    }
                });
        return uniques.isEmpty() ? null : String.join(", ", uniques);
    }

    private static String nettoyer(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }

    // ------------------------------------------------------------------
    // T3 - Recherche multicritères
    // ------------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<Utilisateur> rechercher(RechercheForm f, Long moiId) {
        return utilisateurRepository.rechercher(
                moiId,
                nettoyer(f.getFiliere()),
                f.getAnnee(),
                motif(f.getOption()),
                motif(f.getProfesseur()),
                statut(f.getStatut()),
                motif(f.getQ()));
    }

    /** "Dupont" -> "%dupont%" pour une recherche partielle insensible à la casse. */
    private static String motif(String valeur) {
        String v = nettoyer(valeur);
        return v == null ? null : "%" + v.toLowerCase(Locale.ROOT) + "%";
    }

    private static Statut statut(String valeur) {
        if (valeur == null || valeur.isBlank()) {
            return null;
        }
        try {
            return Statut.valueOf(valeur);
        } catch (IllegalArgumentException e) {
            return null; // valeur inconnue = pas de filtre
        }
    }

    /** Professeurs connus (référentiel + base) pour l'autocomplétion. */
    @Transactional(readOnly = true)
    public List<String> professeursConnus() {
        Set<String> tous = new LinkedHashSet<>(Referentiel.PROFESSEURS);
        tous.addAll(parcoursRepository.findProfesseursDistincts());
        return tous.stream().sorted().collect(Collectors.toList());
    }

    /**
     * Suggestions adaptées au profil (critère d'Adaptabilité) :
     * un étudiant voit des anciens de sa filière (mentorat), un ancien voit des étudiants à accompagner.
     */
    @Transactional(readOnly = true)
    public List<Utilisateur> suggestions(Utilisateur moi) {
        Statut cible = moi.isEtudiant() ? Statut.ANCIEN_DIPLOME : Statut.ETUDIANT;
        List<Utilisateur> liste = moi.getParcours() == null
                ? List.of()
                : utilisateurRepository.findParStatutEtFiliere(cible, moi.getParcours().getFiliere(), moi.getId());
        if (liste.isEmpty()) {
            liste = utilisateurRepository.findByStatutAndIdNot(cible, moi.getId());
        }
        return liste.stream().limit(3).toList();
    }
}
