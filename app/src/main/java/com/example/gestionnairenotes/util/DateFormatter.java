package com.example.gestionnairenotes.util;

import java.util.Calendar;
import java.util.Locale;

/**
 * Formate un horodatage en une date lisible en français : « 01 Juin 2026 ».
 *
 * <p>Les noms de mois sont fixés explicitement (et non déduits de la locale du
 * téléphone) afin de garantir un affichage cohérent avec les maquettes, quel
 * que soit le réglage régional de l'appareil.</p>
 */
public final class DateFormatter {

    private static final String[] MOIS = {
            "Janvier", "Février", "Mars", "Avril", "Mai", "Juin",
            "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre"
    };

    private DateFormatter() {
        // Classe utilitaire : pas d'instanciation.
    }

    public static String format(long timestampMillis) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timestampMillis);

        int day = calendar.get(Calendar.DAY_OF_MONTH);
        int month = calendar.get(Calendar.MONTH);
        int year = calendar.get(Calendar.YEAR);

        return String.format(Locale.FRANCE, "%02d %s %d", day, MOIS[month], year);
    }
}
