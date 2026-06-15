package com.example.gestionnairenotes.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.gestionnairenotes.model.Note;
import com.example.gestionnairenotes.model.NoteColor;
import com.example.gestionnairenotes.model.SortOrder;

import java.util.ArrayList;
import java.util.List;

/**
 * Point d'accès unique aux notes persistées. Cette classe centralise toutes
 * les opérations de lecture et d'écriture en base, ce qui garantit un code
 * propre, non dupliqué et facile à faire évoluer.
 *
 * <p>Un seul {@link NoteDbHelper} est conservé (patron singleton) afin de
 * réutiliser la même connexion à la base pour toute l'application.</p>
 */
public class NoteRepository {

    private static NoteRepository instance;

    private final NoteDbHelper dbHelper;

    private NoteRepository(Context context) {
        this.dbHelper = new NoteDbHelper(context.getApplicationContext());
    }

    public static synchronized NoteRepository getInstance(Context context) {
        if (instance == null) {
            instance = new NoteRepository(context);
        }
        return instance;
    }

    // ----------------------------------------------------------------- Écriture

    /**
     * Insère une nouvelle note et renseigne son identifiant généré.
     *
     * @return l'identifiant attribué à la note.
     */
    public long insert(Note note) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        long id = db.insert(NoteDbHelper.TABLE_NOTES, null,
                NoteDbHelper.toContentValues(note));
        note.setId(id);
        return id;
    }

    /** Met à jour une note existante. */
    public void update(Note note) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.update(
                NoteDbHelper.TABLE_NOTES,
                NoteDbHelper.toContentValues(note),
                NoteDbHelper.COLUMN_ID + " = ?",
                new String[]{String.valueOf(note.getId())});
    }

    /** Supprime la note correspondant à l'identifiant donné. */
    public void delete(long id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(
                NoteDbHelper.TABLE_NOTES,
                NoteDbHelper.COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)});
    }

    /** Active ou désactive l'état favori d'une note (gestion des favoris). */
    public void setFavorite(long id, boolean favorite) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(NoteDbHelper.COLUMN_FAVORITE, favorite ? 1 : 0);
        values.put(NoteDbHelper.COLUMN_UPDATED_AT, System.currentTimeMillis());
        db.update(
                NoteDbHelper.TABLE_NOTES,
                values,
                NoteDbHelper.COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)});
    }

    // ------------------------------------------------------------------ Lecture

    /** Récupère une note par son identifiant, ou {@code null} si absente. */
    public Note findById(long id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
                NoteDbHelper.TABLE_NOTES,
                null,
                NoteDbHelper.COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)},
                null, null, null);
        try {
            if (cursor.moveToFirst()) {
                return mapCursorToNote(cursor);
            }
            return null;
        } finally {
            cursor.close();
        }
    }

    /**
     * Charge les notes en appliquant la recherche par titre, le filtre favoris
     * et le tri demandés.
     *
     * @param query         texte recherché dans le titre (peut être vide).
     * @param favoritesOnly limite le résultat aux notes favorites.
     * @param sortOrder     critère de tri.
     */
    public List<Note> getNotes(String query, boolean favoritesOnly, SortOrder sortOrder) {
        List<String> conditions = new ArrayList<>();
        List<String> arguments = new ArrayList<>();

        if (query != null && !query.trim().isEmpty()) {
            conditions.add(NoteDbHelper.COLUMN_TITLE + " LIKE ?");
            arguments.add("%" + query.trim() + "%");
        }
        if (favoritesOnly) {
            conditions.add(NoteDbHelper.COLUMN_FAVORITE + " = 1");
        }

        String selection = conditions.isEmpty() ? null : join(conditions, " AND ");
        String[] selectionArgs = arguments.isEmpty()
                ? null : arguments.toArray(new String[0]);

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
                NoteDbHelper.TABLE_NOTES,
                null,
                selection,
                selectionArgs,
                null, null,
                buildOrderByClause(sortOrder));

        List<Note> notes = new ArrayList<>();
        try {
            while (cursor.moveToNext()) {
                notes.add(mapCursorToNote(cursor));
            }
        } finally {
            cursor.close();
        }
        return notes;
    }

    /** @return le nombre total de notes enregistrées (compteur de notes). */
    public int count() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + NoteDbHelper.TABLE_NOTES, null);
        try {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        } finally {
            cursor.close();
        }
    }

    // ------------------------------------------------------- Méthodes utilitaires

    /** Traduit un critère de tri en clause SQL ORDER BY. */
    private String buildOrderByClause(SortOrder sortOrder) {
        switch (sortOrder) {
            case DATE_ASC:
                return NoteDbHelper.COLUMN_CREATED_AT + " ASC";
            case TITLE_ASC:
                return NoteDbHelper.COLUMN_TITLE + " COLLATE NOCASE ASC";
            case FAVORITE_FIRST:
                return NoteDbHelper.COLUMN_FAVORITE + " DESC, "
                        + NoteDbHelper.COLUMN_CREATED_AT + " DESC";
            case DATE_DESC:
            default:
                return NoteDbHelper.COLUMN_CREATED_AT + " DESC";
        }
    }

    /** Construit une note à partir de la ligne courante du curseur. */
    private Note mapCursorToNote(Cursor cursor) {
        Note note = new Note();
        note.setId(cursor.getLong(cursor.getColumnIndexOrThrow(NoteDbHelper.COLUMN_ID)));
        note.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(NoteDbHelper.COLUMN_TITLE)));
        note.setContent(cursor.getString(cursor.getColumnIndexOrThrow(NoteDbHelper.COLUMN_CONTENT)));
        note.setColor(NoteColor.fromKey(
                cursor.getString(cursor.getColumnIndexOrThrow(NoteDbHelper.COLUMN_COLOR))));
        note.setFavorite(
                cursor.getInt(cursor.getColumnIndexOrThrow(NoteDbHelper.COLUMN_FAVORITE)) == 1);
        note.setCreatedAt(
                cursor.getLong(cursor.getColumnIndexOrThrow(NoteDbHelper.COLUMN_CREATED_AT)));
        note.setUpdatedAt(
                cursor.getLong(cursor.getColumnIndexOrThrow(NoteDbHelper.COLUMN_UPDATED_AT)));
        return note;
    }

    private static String join(List<String> parts, String separator) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < parts.size(); i++) {
            if (i > 0) {
                builder.append(separator);
            }
            builder.append(parts.get(i));
        }
        return builder.toString();
    }
}
