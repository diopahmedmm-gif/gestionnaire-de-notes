package com.example.gestionnairenotes.ui;

import android.annotation.SuppressLint;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gestionnairenotes.R;
import com.example.gestionnairenotes.model.Note;
import com.example.gestionnairenotes.util.DateFormatter;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

/**
 * Adaptateur de la liste des notes.
 *
 * <p>Chaque carte reprend la couleur de la note et affiche son titre, sa date
 * et son état favori. Les interactions de la maquette sont gérées par un
 * {@link GestureDetector} qui distingue :</p>
 * <ul>
 *     <li>un simple clic → ouverture en modification ;</li>
 *     <li>un double clic → bascule de l'état favori ;</li>
 *     <li>un appui long → menu contextuel (partager / supprimer).</li>
 * </ul>
 */
public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.NoteViewHolder> {

    /** Écoute les interactions de l'utilisateur sur une note. */
    public interface OnNoteInteractionListener {
        void onNoteClicked(Note note);

        void onNoteDoubleClicked(Note note);

        void onNoteLongClicked(Note note, View anchor);
    }

    private final List<Note> notes = new ArrayList<>();
    private final OnNoteInteractionListener listener;

    public NoteAdapter(OnNoteInteractionListener listener) {
        this.listener = listener;
    }

    /** Remplace les notes affichées et rafraîchit la liste. */
    @SuppressLint("NotifyDataSetChanged")
    public void submitNotes(List<Note> newNotes) {
        notes.clear();
        notes.addAll(newNotes);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_note, parent, false);
        return new NoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        holder.bind(notes.get(position));
    }

    @Override
    public int getItemCount() {
        return notes.size();
    }

    // ----------------------------------------------------------------- ViewHolder

    class NoteViewHolder extends RecyclerView.ViewHolder {

        private final MaterialCardView card;
        private final TextView titleView;
        private final TextView dateView;
        private final View favoriteBadge;
        private final GestureDetector gestureDetector;

        @SuppressLint("ClickableViewAccessibility")
        NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            card = (MaterialCardView) itemView;
            titleView = itemView.findViewById(R.id.note_title);
            dateView = itemView.findViewById(R.id.note_date);
            favoriteBadge = itemView.findViewById(R.id.favorite_badge);

            gestureDetector = new GestureDetector(itemView.getContext(),
                    new GestureDetector.SimpleOnGestureListener() {
                        @Override
                        public boolean onSingleTapConfirmed(@NonNull MotionEvent e) {
                            notifyListener(InteractionType.CLICK, null);
                            return true;
                        }

                        @Override
                        public boolean onDoubleTap(@NonNull MotionEvent e) {
                            notifyListener(InteractionType.DOUBLE_CLICK, null);
                            return true;
                        }

                        @Override
                        public void onLongPress(@NonNull MotionEvent e) {
                            notifyListener(InteractionType.LONG_CLICK, itemView);
                        }
                    });

            itemView.setOnTouchListener((view, event) -> {
                gestureDetector.onTouchEvent(event);
                return true;
            });
        }

        void bind(Note note) {
            card.setCardBackgroundColor(note.getColor().toColorInt());
            titleView.setText(note.getTitle());
            dateView.setText(DateFormatter.format(note.getCreatedAt()));
            favoriteBadge.setVisibility(note.isFavorite() ? View.VISIBLE : View.GONE);
        }

        private void notifyListener(InteractionType type, View anchor) {
            int position = getBindingAdapterPosition();
            if (position == RecyclerView.NO_POSITION || listener == null) {
                return;
            }
            Note note = notes.get(position);
            switch (type) {
                case CLICK:
                    listener.onNoteClicked(note);
                    break;
                case DOUBLE_CLICK:
                    listener.onNoteDoubleClicked(note);
                    break;
                case LONG_CLICK:
                    listener.onNoteLongClicked(note, anchor);
                    break;
            }
        }
    }

    private enum InteractionType {
        CLICK, DOUBLE_CLICK, LONG_CLICK
    }
}
