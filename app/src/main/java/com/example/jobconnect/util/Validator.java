package com.example.jobconnect.util;

import android.util.Patterns;

public final class Validator {
    private Validator() {}

    public static boolean estVide(String texte) {
        return texte == null || texte.trim().isEmpty();
    }

    public static boolean emailValide(String email) {
        return !estVide(email)
                && Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches();
    }

    public static boolean motDePasseValide(String motDePasse) {
        return motDePasse != null && motDePasse.length() >= 8;
    }
}
