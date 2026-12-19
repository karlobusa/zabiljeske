package hr.oss.zabiljeske;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.Holder> {
    public interface OnNoteClickListener {
        void onNoteClick(long id);
    }

    private final List<Note> notes = new ArrayList<>();
    private final OnNoteClickListener listener;

    public NoteAdapter(OnNoteClickListener listener) {
        this.listener = listener;
    }

    public void showNotes(List<Note> newNotes) {
        notes.clear();
        notes.addAll(newNotes);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View row = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.note_row, parent, false);
        return new Holder(row);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Note note = notes.get(position);
        holder.title.setText(note.title.trim().isEmpty() ? "Bez naslova" : note.title);
        holder.content.setText(note.content);
        holder.itemView.setOnClickListener(view -> listener.onNoteClick(note.id));
    }

    @Override
    public int getItemCount() {
        return notes.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView title;
        final TextView content;

        Holder(View row) {
            super(row);
            title = row.findViewById(R.id.title);
            content = row.findViewById(R.id.content);
        }
    }
}
