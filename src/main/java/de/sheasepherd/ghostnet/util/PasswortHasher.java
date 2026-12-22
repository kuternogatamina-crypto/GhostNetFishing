package de.sheasepherd.ghostnet.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Erzeugt und prueft gesalzene Passwort-Hashes mit PBKDF2 (HMAC-SHA256).
 * Gespeichert wird "iterationen:salz:hash", jeweils Base64-kodiert.
 */
public final class PasswortHasher {

    private static final String ALGORITHMUS = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONEN = 210_000;
    private static final int SALZ_BYTES = 16;
    private static final int HASH_BITS = 256;
    private static final SecureRandom ZUFALL = new SecureRandom();

    private PasswortHasher() {
    }

    public static String hashen(String passwort) {
        byte[] salz = new byte[SALZ_BYTES];
        ZUFALL.nextBytes(salz);
        byte[] hash = pbkdf2(passwort.toCharArray(), salz, ITERATIONEN);
        Base64.Encoder b64 = Base64.getEncoder();
        return ITERATIONEN + ":" + b64.encodeToString(salz) + ":" + b64.encodeToString(hash);
    }

    public static boolean pruefen(String passwort, String gespeichert) {
        if (passwort == null || gespeichert == null) {
            return false;
        }
        String[] teile = gespeichert.split(":");
        if (teile.length != 3) {
            return false;
        }
        int iterationen = Integer.parseInt(teile[0]);
        Base64.Decoder b64 = Base64.getDecoder();
        byte[] salz = b64.decode(teile[1]);
        byte[] erwartet = b64.decode(teile[2]);
        byte[] berechnet = pbkdf2(passwort.toCharArray(), salz, iterationen);
        // Vergleich in konstanter Zeit
        return MessageDigest.isEqual(erwartet, berechnet);
    }

    private static byte[] pbkdf2(char[] passwort, byte[] salz, int iterationen) {
        PBEKeySpec spec = new PBEKeySpec(passwort, salz, iterationen, HASH_BITS);
        try {
            return SecretKeyFactory.getInstance(ALGORITHMUS).generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("Passwort-Hash konnte nicht berechnet werden", e);
        } finally {
            spec.clearPassword();
        }
    }
}
