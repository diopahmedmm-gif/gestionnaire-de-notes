package com.example.gestionnairenotes.model;

/**
 * Critères de tri possibles pour la liste des notes (fonctionnalité bonus).
 */
public enum SortOrder {

    /** Les notes les plus récentes en premier (tri par défaut). */
    DATE_DESC,

    /** Les notes les plus anciennes en premier. */
    DATE_ASC,

    /** Ordre alphabétique sur le titre (A → Z). */
    TITLE_ASC,

    /** Les favoris regroupés en tête de liste. */
    FAVORITE_FIRST;

    public static SortOrder fromName(String name, SortOrder fallback) {
        if (name != null) {
            for (SortOrder order : values()) {
                if (order.name().equals(name)) {
                    return order;
                }
            }
        }
        return fallback;
    }
}
