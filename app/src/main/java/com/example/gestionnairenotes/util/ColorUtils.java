package com.example.gestionnairenotes.util;

/**
 * Petit utilitaire de couleur pour adapter le contraste de l'interface
 * (par exemple le choix d'icônes claires ou sombres) selon la luminosité
 * d'une couleur de note.
 */
public final class ColorUtils {

    private ColorUtils() {
        // Classe utilitaire : pas d'instanciation.
    }

    /**
     * @return vrai si la couleur est suffisamment claire pour qu'un texte
     * sombre soit plus lisible que du texte clair.
     */
    public static boolean isLight(int color) {
        return androidx.core.graphics.ColorUtils.calculateLuminance(color) > 0.6;
    }
}
