package com.example.gestionnairenotes.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.gestionnairenotes.model.Note;

/**
 * Gère la création et la mise à jour de la base SQLite locale qui assure la
 * persistance des notes (conservation après fermeture et redémarrage de
 * l'application).
 *
 * <p>Cette classe ne s'occupe que du <b>schéma</b> de la base. Les opérations
 * de lecture et d'écriture sont isolées dans {@link NoteRepository}, afin de
 * bien séparer les responsabilités.</p>
 */
public class NoteDbHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "notes.db";
    public static final int DATABASE_VERSION = 2;

    public static final String TABLE_NOTES = "notes";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_TITLE = "title";
    public static final String COLUMN_CONTENT = "content";
    public static final String COLUMN_COLOR = "color";
    public static final String COLUMN_FAVORITE = "favorite";
    public static final String COLUMN_CREATED_AT = "created_at";
    public static final String COLUMN_UPDATED_AT = "updated_at";

    private static final String SQL_CREATE_TABLE =
            "CREATE TABLE " + TABLE_NOTES + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_TITLE + " TEXT NOT NULL, " +
                    COLUMN_CONTENT + " TEXT NOT NULL, " +
                    COLUMN_COLOR + " TEXT NOT NULL, " +
                    COLUMN_FAVORITE + " INTEGER NOT NULL DEFAULT 0, " +
                    COLUMN_CREATED_AT + " INTEGER NOT NULL, " +
                    COLUMN_UPDATED_AT + " INTEGER NOT NULL)";

    public NoteDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_CREATE_TABLE);
        // Jeu de notes de démonstration inséré une seule fois, à la création
        // de la base. Ce sont des notes normales : elles peuvent être modifiées
        // et supprimées, et ne réapparaissent pas après suppression.
        insertDemoNotes(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Stratégie simple : on recrée la table en cas de changement de schéma.
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NOTES);
        onCreate(db);
    }

    private void insertDemoNotes(SQLiteDatabase db) {
        for (Note note : DemoNotes.create()) {
            db.insert(TABLE_NOTES, null, toContentValues(note));
        }
    }

    /**
     * Convertit une note en valeurs prêtes à être écrites en base. Cette
     * méthode est centralisée ici (la classe qui possède le schéma) afin
     * d'être réutilisée par {@link NoteRepository} et par l'insertion des
     * notes de démonstration, sans dupliquer le mappage des colonnes.
     */
    public static ContentValues toContentValues(Note note) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, note.getTitle());
        values.put(COLUMN_CONTENT, note.getContent());
        values.put(COLUMN_COLOR, note.getColor().name());
        values.put(COLUMN_FAVORITE, note.isFavorite() ? 1 : 0);
        values.put(COLUMN_CREATED_AT, note.getCreatedAt());
        values.put(COLUMN_UPDATED_AT, note.getUpdatedAt());
        return values;
    }
}
