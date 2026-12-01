package fr.uga.network.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Hachage des mots de passe avec PBKDF2 (fourni par le JDK, aucune dépendance).
 * Même sans Spring Security, on évite de stocker les mots de passe en clair.
 * Format stocké : "selBase64:hashBase64".
 */
public final class MotDePasseUtil {

    private static final int ITERATIONS = 10_000;
    private static final int LONGUEUR_CLE = 256;
    private static final SecureRandom ALEATOIRE = new SecureRandom();

    private MotDePasseUtil() {
    }

    public static String hacher(String motDePasse) {
        byte[] sel = new byte[16];
        ALEATOIRE.nextBytes(sel);
        byte[] hash = pbkdf2(motDePasse, sel);
        return Base64.getEncoder().encodeToString(sel) + ":" + Base64.getEncoder().encodeToString(hash);
    }

    public static boolean verifier(String motDePasse, String valeurStockee) {
        if (motDePasse == null || valeurStockee == null || !valeurStockee.contains(":")) {
            return false;
        }
        String[] parties = valeurStockee.split(":");
        byte[] sel = Base64.getDecoder().decode(parties[0]);
        byte[] attendu = Base64.getDecoder().decode(parties[1]);
        // Comparaison en temps constant
        return MessageDigest.isEqual(attendu, pbkdf2(motDePasse, sel));
    }

    private static byte[] pbkdf2(String motDePasse, byte[] sel) {
        try {
            PBEKeySpec spec = new PBEKeySpec(motDePasse.toCharArray(), sel, ITERATIONS, LONGUEUR_CLE);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Algorithme de hachage indisponible", e);
        }
    }
}
