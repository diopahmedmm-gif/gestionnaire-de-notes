package com.example.gestionnairenotes.model;

/**
 * Représente une note personnelle.
 *
 * <p>Une note possède un titre, un contenu, une couleur, un état favori et
 * des horodatages de création / dernière modification. L'identifiant vaut
 * {@link #NO_ID} tant que la note n'a pas encore été enregistrée en base.</p>
 */
public class Note {

    /** Identifiant attribué aux notes pas encore persistées. */
    public static final long NO_ID = -1L;

    private long id;
    private String title;
    private String content;
    private NoteColor color;
    private boolean favorite;
    private long createdAt;
    private long updatedAt;

    public Note() {
        this.id = NO_ID;
        this.title = "";
        this.content = "";
        this.color = NoteColor.getDefault();
        this.favorite = false;
        long now = System.currentTimeMillis();
        this.createdAt = now;
        this.updatedAt = now;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public NoteColor getColor() {
        return color;
    }

    public void setColor(NoteColor color) {
        this.color = color;
    }

    public boolean isFavorite() {
        return favorite;
    }

    public void setFavorite(boolean favorite) {
        this.favorite = favorite;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }

    /** Une note est considérée vide si son titre et son contenu sont vides. */
    public boolean isEmpty() {
        return isBlank(title) && isBlank(content);
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
