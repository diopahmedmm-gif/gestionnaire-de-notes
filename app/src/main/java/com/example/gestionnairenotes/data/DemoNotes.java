package com.example.gestionnairenotes.data;

import com.example.gestionnairenotes.model.Note;
import com.example.gestionnairenotes.model.NoteColor;

import java.util.ArrayList;
import java.util.List;

/**
 * Fournit un petit jeu de notes de démonstration (une par couleur de la
 * palette), inséré <b>une seule fois</b> à la création de la base.
 *
 * <p>Ces notes sont des enregistrements normaux : l'utilisateur peut les
 * modifier, les mettre en favori ou les supprimer librement. Une fois
 * supprimées, elles ne réapparaissent pas (le jeu de données n'est pas
 * réinjecté à chaque démarrage).</p>
 */
public final class DemoNotes {

    private DemoNotes() {
        // Classe utilitaire : pas d'instanciation.
    }

    /**
     * Construit les notes de démonstration. Les dates de création sont
     * légèrement décalées afin que le tri par date conserve un ordre stable
     * (du vert en haut au gris en bas).
     */
    public static List<Note> create() {
        List<Note> notes = new ArrayList<>();
        long now = System.currentTimeMillis();
        long oneMinute = 60_000L;

        notes.add(build(
                "Liste de courses",
                "Penser à acheter : pain, lait, œufs, tomates et café.\n"
                        + "Passer aussi à la pharmacie récupérer l'ordonnance.\n"
                        + "Ne pas oublier les sacs réutilisables avant de partir.",
                NoteColor.VERT, false, now));

        notes.add(build(
                "Urgent — Projet TP",
                "Date limite de dépôt fixée au 20 juin 2026.\n"
                        + "Finaliser la persistance locale et tester les favoris.\n"
                        + "Envoyer le lien GitHub par mail à l'enseignant avant ce soir.",
                NoteColor.ROUGE, true, now - oneMinute));

        notes.add(build(
                "Idées de voyage",
                "Lorem ipsum dolor sit amet, consectetur adipiscing elit.\n"
                        + "Comparer les vols pour Dakar, Marrakech et Lisbonne.\n"
                        + "Réserver l'hôtel deux semaines à l'avance pour un meilleur prix.\n"
                        + "Prévoir un budget pour les activités et la nourriture locale.",
                NoteColor.BLEU, false, now - 2 * oneMinute));

        notes.add(build(
                "Citation du jour",
                "« La simplicité est la sophistication suprême. »\n"
                        + "Un bon code se lit comme une histoire bien écrite.\n"
                        + "Avancer un petit pas chaque jour vaut mieux qu'un grand saut rare.",
                NoteColor.JAUNE, true, now - 3 * oneMinute));

        notes.add(build(
                "Recette rapide",
                "Pâtes à l'ail et à l'huile d'olive en 15 minutes.\n"
                        + "Faire revenir l'ail, ajouter le piment et le persil.\n"
                        + "Mélanger avec les pâtes encore chaudes et servir aussitôt.",
                NoteColor.ORANGE, false, now - 4 * oneMinute));

        notes.add(build(
                "Notes diverses",
                "Curabitur tempor quis eros tempus lacinia. Nam bibendum "
                        + "pellentesque quam a convallis. Sed ut vulputate nisi.\n"
                        + "Rappeler à Amadou pour la réunion de mercredi à 14h.\n"
                        + "Sauvegarder le projet sur une clé USB en plus de GitHub.",
                NoteColor.GRIS, false, now - 5 * oneMinute));

        return notes;
    }

    private static Note build(String title, String content, NoteColor color,
                              boolean favorite, long createdAt) {
        Note note = new Note();
        note.setTitle(title);
        note.setContent(content);
        note.setColor(color);
        note.setFavorite(favorite);
        note.setCreatedAt(createdAt);
        note.setUpdatedAt(createdAt);
        return note;
    }
}
