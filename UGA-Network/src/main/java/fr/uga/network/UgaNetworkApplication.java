package fr.uga.network;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entrée de l'application UGA Network.
 *
 * Organisation MVC du projet :
 *  - model       : entités JPA (le Modèle)
 *  - repository  : accès aux données (Spring Data JPA)
 *  - service     : logique métier
 *  - controller  : contrôleurs qui renvoient des vues Thymeleaf (@Controller)
 *  - api         : contrôleurs REST appelés en JavaScript / Fetch (@RestController)
 *  - templates   : les Vues (src/main/resources/templates)
 */
@SpringBootApplication
public class UgaNetworkApplication {

    public static void main(String[] args) {
        SpringApplication.run(UgaNetworkApplication.class, args);
    }
}
