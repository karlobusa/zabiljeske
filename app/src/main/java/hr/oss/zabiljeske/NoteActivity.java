package hr.oss.zabiljeske;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class NoteActivity extends AppCompatActivity {
    public static final String EXTRA_ID = "hr.oss.zabiljeske.NOTE_ID";

    private AppDatabase database;
    private long noteId;
    private EditText title;
    private EditText content;
    private Button save;
    private Button delete;
    private boolean ready;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_note);

        database = AppDatabase.getInstance(this);
        noteId = getIntent().getLongExtra(EXTRA_ID, 0);
        title = findViewById(R.id.title);
        content = findViewById(R.id.content);
        save = findViewById(R.id.save);
        delete = findViewById(R.id.delete);
        TextView heading = findViewById(R.id.heading);
        heading.setText(noteId == 0 ? "Nova bilješka" : "Uredi bilješku");
        delete.setVisibility(noteId == 0 ? View.GONE : View.VISIBLE);

        save.setOnClickListener(view -> saveNote());
        delete.setOnClickListener(view -> confirmDelete());

        if (noteId == 0 || (state != null && state.getBoolean("ready"))) {
            setReady(true);
        } else {
            openNote();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        state.putBoolean("ready", ready);
        super.onSaveInstanceState(state);
    }

    private void setReady(boolean ready) {
        this.ready = ready;
        title.setEnabled(ready);
        content.setEnabled(ready);
        save.setEnabled(ready);
        delete.setEnabled(ready);
    }

    private void openNote() {
        setReady(false);
        AppDatabase.executor.execute(() -> {
            try {
                Note note = database.noteDao().getById(noteId);
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    if (note == null) {
                        Toast.makeText(this, "Bilješka više ne postoji.", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        title.setText(note.title);
                        content.setText(note.content);
                        setReady(true);
                    }
                });
            } catch (RuntimeException error) {
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    Toast.makeText(this, "Greška pri čitanju bilješke.", Toast.LENGTH_SHORT).show();
                    finish();
                });
            }
        });
    }

    private void saveNote() {
        String enteredTitle = title.getText().toString().trim();
        String enteredContent = content.getText().toString();

        if (enteredTitle.isEmpty() && enteredContent.trim().isEmpty()) {
            Toast.makeText(this, "Upiši naslov ili sadržaj bilješke.", Toast.LENGTH_SHORT).show();
            return;
        }

        Note note = new Note();
        note.id = noteId;
        note.title = enteredTitle;
        note.content = enteredContent;
        setReady(false);

        AppDatabase.executor.execute(() -> {
            try {
                if (note.id == 0) {
                    database.noteDao().insert(note);
                } else {
                    database.noteDao().update(note);
                }
                finishAfterWrite();
            } catch (RuntimeException error) {
                showWriteError();
            }
        });
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Izbrisati bilješku?")
                .setMessage("Želiš li trajno obrisati ovu bilješku?")
                .setNegativeButton("Odustani", null)
                .setPositiveButton("Delete", (dialog, which) -> deleteNote())
                .show();
    }

    private void deleteNote() {
        Note note = new Note();
        note.id = noteId;
        setReady(false);

        AppDatabase.executor.execute(() -> {
            try {
                database.noteDao().delete(note);
                finishAfterWrite();
            } catch (RuntimeException error) {
                showWriteError();
            }
        });
    }

    private void finishAfterWrite() {
        runOnUiThread(() -> {
            if (!isDestroyed()) finish();
        });
    }

    private void showWriteError() {
        runOnUiThread(() -> {
            if (isFinishing() || isDestroyed()) return;
            Toast.makeText(this, "Greška pri promjeni bilješke.", Toast.LENGTH_SHORT).show();
            setReady(true);
        });
    }
}
