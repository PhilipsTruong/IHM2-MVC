package fr.uga.network.util;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Formatage des dates pour l'affichage ("il y a 5 min", "21:50"...).
 * Accessible dans Thymeleaf via : ${@dates.relative(pub.dateCreation)}
 */
@Component("dates")
public class DateAffichage {

    private static final DateTimeFormatter JOUR = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter JOUR_COURT = DateTimeFormatter.ofPattern("dd/MM");
    private static final DateTimeFormatter HEURE = DateTimeFormatter.ofPattern("HH:mm");

    /** Ex : "à l’instant", "il y a 12 min", "il y a 3 h", "il y a 2 j", "14/11/2026". */
    public String relative(LocalDateTime date) {
        if (date == null) {
            return "";
        }
        Duration ecart = Duration.between(date, LocalDateTime.now());
        long minutes = ecart.toMinutes();
        if (minutes < 1) {
            return "à l’instant";
        }
        if (minutes < 60) {
            return "il y a " + minutes + " min";
        }
        long heures = ecart.toHours();
        if (heures < 24) {
            return "il y a " + heures + " h";
        }
        long jours = ecart.toDays();
        if (jours < 7) {
            return "il y a " + jours + " j";
        }
        return date.format(JOUR);
    }

    /** Heure si la date est aujourd'hui ("21:50"), sinon le jour ("28/11"). */
    public String court(LocalDateTime date) {
        if (date == null) {
            return "";
        }
        return date.toLocalDate().equals(LocalDate.now()) ? date.format(HEURE) : date.format(JOUR_COURT);
    }

    /** Ex : "28/11 · 21:50" (bulles de la messagerie). */
    public String complet(LocalDateTime date) {
        if (date == null) {
            return "";
        }
        return date.toLocalDate().equals(LocalDate.now())
                ? date.format(HEURE)
                : date.format(JOUR_COURT) + " · " + date.format(HEURE);
    }
}
