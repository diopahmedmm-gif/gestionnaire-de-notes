package com.example.gestionnairenotes.util;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

import com.example.gestionnairenotes.model.SortOrder;

/**
 * Centralise les préférences de l'utilisateur (mode sombre et tri choisi),
 * stockées dans un fichier {@code SharedPreferences}. Regrouper ces accès
 * dans une seule classe évite la duplication de la logique de lecture/écriture
 * à travers les activités.
 */
public final class AppPreferences {

    private static final String FILE_NAME = "settings";
    private static final String KEY_DARK_MODE = "dark_mode";
    private static final String KEY_SORT_ORDER = "sort_order";

    private AppPreferences() {
        // Classe utilitaire : pas d'instanciation.
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext()
                .getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE);
    }

    // ---------------------------------------------------------------- Mode sombre

    public static boolean isDarkMode(Context context) {
        return prefs(context).getBoolean(KEY_DARK_MODE, false);
    }

    public static void setDarkMode(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_DARK_MODE, enabled).apply();
        applyTheme(enabled);
    }

    /** Applique le thème enregistré (à appeler au démarrage de l'application). */
    public static void applySavedTheme(Context context) {
        applyTheme(isDarkMode(context));
    }

    private static void applyTheme(boolean darkMode) {
        AppCompatDelegate.setDefaultNightMode(
                darkMode ? AppCompatDelegate.MODE_NIGHT_YES
                        : AppCompatDelegate.MODE_NIGHT_NO);
    }

    // ----------------------------------------------------------------------- Tri

    public static SortOrder getSortOrder(Context context) {
        String stored = prefs(context).getString(KEY_SORT_ORDER, null);
        return SortOrder.fromName(stored, SortOrder.DATE_DESC);
    }

    public static void setSortOrder(Context context, SortOrder order) {
        prefs(context).edit().putString(KEY_SORT_ORDER, order.name()).apply();
    }
}
