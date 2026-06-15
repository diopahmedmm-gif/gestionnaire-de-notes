package com.example.gestionnairenotes.ui;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.example.gestionnairenotes.R;
import com.example.gestionnairenotes.data.NoteRepository;
import com.example.gestionnairenotes.model.Note;
import com.example.gestionnairenotes.model.NoteColor;
import com.example.gestionnairenotes.util.AppPreferences;
import com.example.gestionnairenotes.util.ColorUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * Écran de création et de modification d'une note.
 *
 * <p>La même activité gère les deux cas afin d'éviter la duplication : le mode
 * est déterminé par la présence (modification) ou l'absence (création) d'un
 * identifiant de note dans l'intent. Le formulaire permet de saisir le titre,
 * le contenu et de choisir la couleur ; une note vide ne peut pas être
 * enregistrée.</p>
 */
public class NoteEditorActivity extends AppCompatActivity {

    /** Identifiant de la note à modifier (absent en mode création). */
    public static final String EXTRA_NOTE_ID = "extra_note_id";
    /** Couleur initiale choisie dans la palette (mode création). */
    public static final String EXTRA_COLOR_KEY = "extra_color_key";

    private NoteRepository repository;

    private LinearLayout editorRoot;
    private ImageButton shareButton;
    private ImageButton deleteButton;
    private LinearLayout colorPicker;
    private EditText titleInput;
    private EditText contentInput;
    private MaterialButton saveButton;

    private final NoteColor[] availableColors = NoteColor.values();
    private ImageView[] colorChecks;

    private Note editedNote;
    private boolean editMode;
    private NoteColor selectedColor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppPreferences.applySavedTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_note_editor);

        repository = NoteRepository.getInstance(this);

        bindViews();
        configureMode();
        buildColorPicker();
        applyColor(selectedColor);
        setupActions();
    }

    // ------------------------------------------------------------ Initialisation

    private void bindViews() {
        editorRoot = findViewById(R.id.editor_root);
        shareButton = findViewById(R.id.share_button);
        deleteButton = findViewById(R.id.delete_button);
        colorPicker = findViewById(R.id.color_picker);
        titleInput = findViewById(R.id.title_input);
        contentInput = findViewById(R.id.content_input);
        saveButton = findViewById(R.id.save_button);
    }

    /** Détermine le mode (création ou modification) et pré-remplit le formulaire. */
    private void configureMode() {
        long noteId = getIntent().getLongExtra(EXTRA_NOTE_ID, Note.NO_ID);
        editMode = noteId != Note.NO_ID;

        if (editMode) {
            editedNote = repository.findById(noteId);
            if (editedNote == null) {
                // La note a disparu (supprimée entre-temps) : on quitte proprement.
                finish();
                return;
            }
            titleInput.setText(editedNote.getTitle());
            contentInput.setText(editedNote.getContent());
            selectedColor = editedNote.getColor();
            saveButton.setText(R.string.update);
            shareButton.setVisibility(View.VISIBLE);
            deleteButton.setVisibility(View.VISIBLE);
        } else {
            selectedColor = NoteColor.fromKey(getIntent().getStringExtra(EXTRA_COLOR_KEY));
            saveButton.setText(R.string.create);
            shareButton.setVisibility(View.GONE);
            deleteButton.setVisibility(View.GONE);
        }
    }

    /** Crée la rangée de pastilles de couleur sélectionnables. */
    private void buildColorPicker() {
        colorPicker.removeAllViews();
        colorChecks = new ImageView[availableColors.length];

        int dotSize = getResources().getDimensionPixelSize(R.dimen.editor_color_dot_size);
        int margin = dpToPx(6);
        int checkSize = dpToPx(20);

        for (int i = 0; i < availableColors.length; i++) {
            NoteColor color = availableColors[i];

            FrameLayout dot = new FrameLayout(this);
            LinearLayout.LayoutParams dotParams = new LinearLayout.LayoutParams(dotSize, dotSize);
            dotParams.setMargins(margin, 0, margin, 0);
            dot.setLayoutParams(dotParams);

            View circle = new View(this);
            circle.setLayoutParams(new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT));
            circle.setBackgroundResource(R.drawable.bg_circle);
            ViewCompat.setBackgroundTintList(circle, ColorStateList.valueOf(color.toColorInt()));
            dot.addView(circle);

            ImageView check = new ImageView(this);
            FrameLayout.LayoutParams checkParams =
                    new FrameLayout.LayoutParams(checkSize, checkSize, Gravity.CENTER);
            check.setLayoutParams(checkParams);
            check.setImageResource(R.drawable.ic_check);
            check.setColorFilter(ColorUtils.isLight(color.toColorInt()) ? Color.BLACK : Color.WHITE);
            check.setVisibility(View.GONE);
            dot.addView(check);
            colorChecks[i] = check;

            final NoteColor pickedColor = color;
            dot.setContentDescription(color.name());
            dot.setOnClickListener(v -> selectColor(pickedColor));

            colorPicker.addView(dot);
        }
    }

    private void setupActions() {
        findViewById(R.id.back_button).setOnClickListener(v -> finish());
        saveButton.setOnClickListener(v -> saveNote());
        shareButton.setOnClickListener(v -> shareNote());
        deleteButton.setOnClickListener(v -> confirmDelete());
    }

    // --------------------------------------------------------------- Couleur

    private void selectColor(NoteColor color) {
        selectedColor = color;
        applyColor(color);
    }

    /** Applique la couleur choisie au fond, à la barre d'état et à la sélection. */
    private void applyColor(NoteColor color) {
        int colorInt = color.toColorInt();
        editorRoot.setBackgroundColor(colorInt);

        getWindow().setStatusBarColor(colorInt);
        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(ColorUtils.isLight(colorInt));

        for (int i = 0; i < availableColors.length; i++) {
            boolean isSelected = availableColors[i] == color;
            colorChecks[i].setVisibility(isSelected ? View.VISIBLE : View.GONE);
        }
    }

    // ------------------------------------------------------- Enregistrement

    private void saveNote() {
        String title = titleInput.getText().toString().trim();
        String content = contentInput.getText().toString().trim();

        // Règle métier : une note vide ne peut pas être enregistrée.
        if (title.isEmpty()) {
            titleInput.setError(getString(R.string.error_empty_note));
            titleInput.requestFocus();
            Toast.makeText(this, R.string.error_empty_note, Toast.LENGTH_SHORT).show();
            return;
        }

        if (editMode) {
            editedNote.setTitle(title);
            editedNote.setContent(content);
            editedNote.setColor(selectedColor);
            editedNote.setUpdatedAt(System.currentTimeMillis());
            repository.update(editedNote);
            Toast.makeText(this, R.string.note_updated, Toast.LENGTH_SHORT).show();
        } else {
            Note note = new Note();
            note.setTitle(title);
            note.setContent(content);
            note.setColor(selectedColor);
            repository.insert(note);
            Toast.makeText(this, R.string.note_saved, Toast.LENGTH_SHORT).show();
        }
        finish();
    }

    // --------------------------------------------------------- Partage / suppr.

    private void shareNote() {
        String title = titleInput.getText().toString().trim();
        String content = contentInput.getText().toString().trim();
        String body = title;
        if (!content.isEmpty()) {
            body += "\n\n" + content;
        }
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.share_subject, title));
        shareIntent.putExtra(Intent.EXTRA_TEXT, body);
        startActivity(Intent.createChooser(shareIntent, getString(R.string.share_note)));
    }

    private void confirmDelete() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_confirm_title)
                .setMessage(R.string.delete_confirm_message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.confirm_delete, (dialog, which) -> {
                    if (editedNote != null) {
                        repository.delete(editedNote.getId());
                        Toast.makeText(this, R.string.note_deleted, Toast.LENGTH_SHORT).show();
                    }
                    finish();
                })
                .show();
    }

    // --------------------------------------------------------------- Utilitaire

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }
}
