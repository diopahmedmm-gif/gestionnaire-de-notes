package com.example.gestionnairenotes.model;

import android.graphics.Color;

/**
 * Palette de couleurs disponibles pour une note.
 *
 * <p>L'ordre de déclaration correspond à l'ordre d'affichage de la palette
 * dans les maquettes (Vert, Rouge, Bleu, Jaune, Orange, Gris). Chaque couleur
 * connaît son code hexadécimal officiel ; la valeur stockée en base de données
 * est le nom de la constante ({@link #name()}), ce qui rend la persistance
 * stable même si les codes couleurs évoluent.</p>
 */
public enum NoteColor {

    VERT("#219653"),
    ROUGE("#EB5757"),
    BLEU("#2F80ED"),
    JAUNE("#F2C94C"),
    ORANGE("#F2994A"),
    GRIS("#828282");

    private final String hexCode;

    NoteColor(String hexCode) {
        this.hexCode = hexCode;
    }

    /** @return le code couleur hexadécimal (ex. "#219653"). */
    public String getHexCode() {
        return hexCode;
    }

    /** @return la couleur sous forme d'entier ARGB utilisable par les vues. */
    public int toColorInt() {
        return Color.parseColor(hexCode);
    }

    /**
     * Reconstruit une couleur à partir de la valeur stockée en base.
     * Retourne la couleur par défaut si la clé est inconnue, afin de ne
     * jamais faire planter l'application sur une donnée corrompue.
     */
    public static NoteColor fromKey(String key) {
        if (key != null) {
            for (NoteColor color : values()) {
                if (color.name().equals(key)) {
                    return color;
                }
            }
        }
        return getDefault();
    }

    /** Couleur appliquée par défaut à une nouvelle note. */
    public static NoteColor getDefault() {
        return VERT;
    }
}
