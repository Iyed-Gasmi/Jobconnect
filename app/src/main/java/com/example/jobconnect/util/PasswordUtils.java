package com.example.jobconnect.util;

import android.util.Base64;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PasswordUtils {
    private static final int ITERATIONS = 120000;
    private static final int LONGUEUR_BITS = 160;

    private PasswordUtils() {}

    // Retourne "sel:empreinte"
    public static String hacher(String motDePasse) {
        byte[] sel = new byte[16];
        new SecureRandom().nextBytes(sel);
        byte[] empreinte = calculer(motDePasse, sel);
        return Base64.encodeToString(sel, Base64.NO_WRAP) + ":"
                + Base64.encodeToString(empreinte, Base64.NO_WRAP);
    }

    public static boolean verifier(String motDePasse, String valeurStockee) {
        String[] parties = valeurStockee.split(":");
        if (parties.length != 2) {
            return false;
        }
        byte[] sel = Base64.decode(parties[0], Base64.NO_WRAP);
        byte[] attendue = Base64.decode(parties[1], Base64.NO_WRAP);
        return MessageDigest.isEqual(attendue, calculer(motDePasse, sel));
    }

    private static byte[] calculer(String motDePasse, byte[] sel) {
        PBEKeySpec spec = new PBEKeySpec(
                motDePasse.toCharArray(), sel, ITERATIONS, LONGUEUR_BITS);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1")
                    .generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Hachage impossible", e);
        } finally {
            spec.clearPassword();
        }
    }
}