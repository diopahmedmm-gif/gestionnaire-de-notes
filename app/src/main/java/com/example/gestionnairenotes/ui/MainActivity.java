package com.example.gestionnairenotes.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gestionnairenotes.R;
import com.example.gestionnairenotes.data.NoteRepository;
import com.example.gestionnairenotes.model.Note;
import com.example.gestionnairenotes.model.NoteColor;
import com.example.gestionnairenotes.model.SortOrder;
import com.example.gestionnairenotes.util.AppPreferences;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import android.content.res.ColorStateList;

import java.util.List;

/**
 * Écran principal : liste des notes, recherche, filtre favoris, tri, compteur,
 * mode sombre et palette de couleurs pour créer une nouvelle note.
 */
public class MainActivity extends AppCompatActivity
        implements NoteAdapter.OnNoteInteractionListener {

    private NoteRepository repository;
    private NoteAdapter adapter;

    private View rootView;
    private RecyclerView recyclerView;
    private EditText searchInput;
    private TextView favorisButton;
    private ImageButton moreButton;
    private TextView noteCounter;
    private TextView emptyView;
    private FloatingActionButton fab;
    private LinearLayout paletteContainer;

    private String searchQuery = "";
    private boolean favoritesOnly = false;
    private boolean paletteOpen = false;
    private SortOrder sortOrder = SortOrder.DATE_DESC;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Le thème (clair / sombre) doit être appliqué avant l'inflation des vues.
        AppPreferences.applySavedTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        repository = NoteRepository.getInstance(this);
        sortOrder = AppPreferences.getSortOrder(this);

        bindViews();
        setupRecyclerView();
        setupSearch();
        setupActions();
        buildColorPalette();
        registerBackHandler();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Rechargement systématique : la liste reflète les créations /
        // modifications effectuées dans l'éditeur.
        refreshNotes();
    }

    // ------------------------------------------------------------ Initialisation

    private void bindViews() {
        rootView = findViewById(R.id.main_root);
        recyclerView = findViewById(R.id.notes_recycler);
        searchInput = findViewById(R.id.search_input);
        favorisButton = findViewById(R.id.favoris_button);
        moreButton = findViewById(R.id.more_button);
        noteCounter = findViewById(R.id.note_counter);
        emptyView = findViewById(R.id.empty_view);
        fab = findViewById(R.id.fab);
        paletteContainer = findViewById(R.id.palette_container);
    }

    private void setupRecyclerView() {
        adapter = new NoteAdapter(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView rv, int dx, int dy) {
                if (paletteOpen && dy != 0) {
                    closePalette();
                }
            }
        });
    }

    private void setupSearch() {
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s.toString();
                refreshNotes();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void setupActions() {
        favorisButton.setActivated(favoritesOnly);
        favorisButton.setOnClickListener(v -> {
            favoritesOnly = !favoritesOnly;
            favorisButton.setActivated(favoritesOnly);
            refreshNotes();
        });

        moreButton.setOnClickListener(this::showOptionsMenu);

        fab.setOnClickListener(v -> togglePalette());
    }

    /** Construit dynamiquement la palette de couleurs au-dessus du bouton +. */
    private void buildColorPalette() {
        paletteContainer.removeAllViews();
        int dotSize = getResources().getDimensionPixelSize(R.dimen.palette_dot_size);
        int margin = getResources().getDimensionPixelSize(R.dimen.note_card_margin_vertical);

        for (NoteColor color : NoteColor.values()) {
            View dot = new View(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dotSize, dotSize);
            params.setMargins(margin, margin, margin, margin);
            dot.setLayoutParams(params);
            dot.setBackgroundResource(R.drawable.bg_circle);
            ViewCompat.setBackgroundTintList(dot, ColorStateList.valueOf(color.toColorInt()));
            dot.setContentDescription(color.name());
            dot.setOnClickListener(v -> {
                closePalette();
                openEditorForCreation(color);
            });
            paletteContainer.addView(dot);
        }
    }

    private void registerBackHandler() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (paletteOpen) {
                    closePalette();
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    // --------------------------------------------------------------- Affichage

    private void refreshNotes() {
        List<Note> notes = repository.getNotes(searchQuery, favoritesOnly, sortOrder);
        adapter.submitNotes(notes);
        updateCounter();
        updateEmptyState(notes.isEmpty());
    }

    private void updateCounter() {
        int total = repository.count();
        if (total == 0) {
            noteCounter.setVisibility(View.GONE);
            return;
        }
        noteCounter.setVisibility(View.VISIBLE);
        noteCounter.setText(total == 1
                ? getString(R.string.note_count_one)
                : getString(R.string.note_count_other, total));
    }

    private void updateEmptyState(boolean listEmpty) {
        if (!listEmpty) {
            emptyView.setVisibility(View.GONE);
            return;
        }
        emptyView.setVisibility(View.VISIBLE);
        if (!searchQuery.trim().isEmpty()) {
            emptyView.setText(R.string.empty_search);
        } else if (favoritesOnly) {
            emptyView.setText(R.string.empty_favorites);
        } else {
            emptyView.setText(R.string.empty_notes);
        }
    }

    // ------------------------------------------------------------- Menu options

    private void showOptionsMenu(View anchor) {
        PopupMenu popup = new PopupMenu(this, anchor);
        popup.getMenuInflater().inflate(R.menu.menu_main, popup.getMenu());

        checkCurrentSortItem(popup);
        popup.getMenu().findItem(R.id.menu_dark_mode)
                .setChecked(AppPreferences.isDarkMode(this));

        popup.setOnMenuItemClickListener(this::handleOptionsMenuSelection);
        popup.show();
    }

    private void checkCurrentSortItem(PopupMenu popup) {
        int itemId;
        switch (sortOrder) {
            case DATE_ASC:
                itemId = R.id.sort_date_asc;
                break;
            case TITLE_ASC:
                itemId = R.id.sort_title;
                break;
            case FAVORITE_FIRST:
                itemId = R.id.sort_favorite;
                break;
            case DATE_DESC:
            default:
                itemId = R.id.sort_date_desc;
                break;
        }
        popup.getMenu().findItem(itemId).setChecked(true);
    }

    private boolean handleOptionsMenuSelection(android.view.MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.sort_date_desc) {
            applySortOrder(SortOrder.DATE_DESC);
        } else if (id == R.id.sort_date_asc) {
            applySortOrder(SortOrder.DATE_ASC);
        } else if (id == R.id.sort_title) {
            applySortOrder(SortOrder.TITLE_ASC);
        } else if (id == R.id.sort_favorite) {
            applySortOrder(SortOrder.FAVORITE_FIRST);
        } else if (id == R.id.menu_dark_mode) {
            toggleDarkMode();
        } else {
            return false;
        }
        return true;
    }

    private void applySortOrder(SortOrder order) {
        sortOrder = order;
        AppPreferences.setSortOrder(this, order);
        refreshNotes();
    }

    private void toggleDarkMode() {
        boolean enableDark = !AppPreferences.isDarkMode(this);
        // Met à jour la préférence puis réapplique le thème : l'activité est
        // recréée automatiquement avec le nouveau mode.
        AppPreferences.setDarkMode(this, enableDark);
    }

    // ---------------------------------------------------------------- Palette

    private void togglePalette() {
        if (paletteOpen) {
            closePalette();
        } else {
            openPalette();
        }
    }

    private void openPalette() {
        paletteOpen = true;
        paletteContainer.setVisibility(View.VISIBLE);
        paletteContainer.setAlpha(0f);
        paletteContainer.setTranslationY(24f);
        paletteContainer.animate().alpha(1f).translationY(0f).setDuration(150).start();
    }

    private void closePalette() {
        paletteOpen = false;
        paletteContainer.animate()
                .alpha(0f)
                .translationY(24f)
                .setDuration(120)
                .withEndAction(() -> paletteContainer.setVisibility(View.GONE))
                .start();
    }

    // ----------------------------------------------- Interactions sur une note

    @Override
    public void onNoteClicked(Note note) {
        openEditorForEdition(note);
    }

    @Override
    public void onNoteDoubleClicked(Note note) {
        boolean newFavorite = !note.isFavorite();
        repository.setFavorite(note.getId(), newFavorite);
        refreshNotes();
        Snackbar.make(rootView,
                        newFavorite ? R.string.added_to_favorites : R.string.removed_from_favorites,
                        Snackbar.LENGTH_SHORT)
                .setAnchorView(fab)
                .show();
    }

    @Override
    public void onNoteLongClicked(Note note, View anchor) {
        PopupMenu popup = new PopupMenu(this, anchor);
        popup.getMenuInflater().inflate(R.menu.menu_note_context, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.action_share) {
                shareNote(note);
                return true;
            } else if (id == R.id.action_delete) {
                confirmDelete(note);
                return true;
            }
            return false;
        });
        popup.show();
    }

    // --------------------------------------------------------- Partage / suppr.

    private void shareNote(Note note) {
        String body = note.getTitle();
        if (note.getContent() != null && !note.getContent().trim().isEmpty()) {
            body += "\n\n" + note.getContent();
        }
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.share_subject, note.getTitle()));
        shareIntent.putExtra(Intent.EXTRA_TEXT, body);
        startActivity(Intent.createChooser(shareIntent, getString(R.string.share_note)));
    }

    private void confirmDelete(Note note) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_confirm_title)
                .setMessage(R.string.delete_confirm_message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.confirm_delete, (dialog, which) -> deleteNote(note))
                .show();
    }

    private void deleteNote(Note note) {
        repository.delete(note.getId());
        refreshNotes();
        Snackbar.make(rootView, R.string.note_deleted, Snackbar.LENGTH_LONG)
                .setAnchorView(fab)
                .setAction(R.string.undo, v -> {
                    repository.insert(note);
                    refreshNotes();
                })
                .show();
    }

    // ------------------------------------------------------- Navigation éditeur

    private void openEditorForCreation(NoteColor color) {
        Intent intent = new Intent(this, NoteEditorActivity.class);
        intent.putExtra(NoteEditorActivity.EXTRA_COLOR_KEY, color.name());
        startActivity(intent);
    }

    private void openEditorForEdition(Note note) {
        Intent intent = new Intent(this, NoteEditorActivity.class);
        intent.putExtra(NoteEditorActivity.EXTRA_NOTE_ID, note.getId());
        startActivity(intent);
    }
}
