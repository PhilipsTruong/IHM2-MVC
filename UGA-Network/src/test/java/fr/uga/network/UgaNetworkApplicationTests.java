package fr.uga.network;

import fr.uga.network.dto.RechercheForm;
import fr.uga.network.repository.UtilisateurRepository;
import fr.uga.network.service.UtilisateurService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests de base : le contexte démarre, le jeu de données est chargé
 * et le scénario de recherche n°1 renvoie les bons profils.
 */
@SpringBootTest
class UgaNetworkApplicationTests {

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private UtilisateurService utilisateurService;

    @Test
    void jeuDeDonneesCharge() {
        assertEquals(6, utilisateurRepository.count());
    }

    @Test
    void rechercheInformatique2023Dupont() {
        Long leaId = utilisateurRepository.findByEmailIgnoreCase("lea.moreau@etu.univ-grenoble-alpes.fr").orElseThrow().getId();
        RechercheForm f = new RechercheForm();
        f.setFiliere("Informatique");
        f.setAnnee(2023);
        f.setProfesseur("M. Dupont");
        assertEquals(2, utilisateurService.rechercher(f, leaId).size());
    }

    @Test
    void rechercheSansResultat() {
        RechercheForm f = new RechercheForm();
        f.setFiliere("MIAGE");
        f.setAnnee(2010);
        assertTrue(utilisateurService.rechercher(f, 1L).isEmpty());
    }
}
