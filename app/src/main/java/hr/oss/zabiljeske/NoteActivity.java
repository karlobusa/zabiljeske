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
    private static final String EDITOR_ENABLED = "editorEnabled";

    private AppDatabase database;
    private long noteId;
    private EditText titleInput;
    private EditText contentInput;
    private Button saveButton;
    private Button deleteButton;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_note);

        database = AppDatabase.getInstance(this);
        noteId = getIntent().getLongExtra(EXTRA_ID, 0);
        titleInput = findViewById(R.id.title);
        contentInput = findViewById(R.id.content);
        saveButton = findViewById(R.id.save);
        deleteButton = findViewById(R.id.delete);
        TextView heading = findViewById(R.id.heading);

        saveButton.setOnClickListener(view -> saveNote());
        deleteButton.setOnClickListener(view -> confirmDelete());

        if (noteId == 0) {
            heading.setText("Nova bilješka");
            deleteButton.setVisibility(View.GONE);
            setEditorEnabled(true);
            return;
        }

        heading.setText("Uredi bilješku");
        if (state != null && state.getBoolean(EDITOR_ENABLED)) {
            // Android vraća tekst koji je korisnik upisao prije rotacije.
            setEditorEnabled(true);
            return;
        }

        setEditorEnabled(false);
        AppDatabase.executor.execute(() -> loadNote());
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        // Pamti je li bilješka bila učitana da ne prepišemo uneseni tekst.
        state.putBoolean(EDITOR_ENABLED, saveButton.isEnabled());
        super.onSaveInstanceState(state);
    }

    private void setEditorEnabled(boolean enabled) {
        // Sprječava izmjene i ponovljene klikove tijekom rada s bazom.
        titleInput.setEnabled(enabled);
        contentInput.setEnabled(enabled);
        saveButton.setEnabled(enabled);
        deleteButton.setEnabled(enabled);
    }

    private void loadNote() {
        Note note;
        try {
            note = database.noteDao().getById(noteId);
        } catch (RuntimeException error) {
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                Toast.makeText(this, "Greška pri čitanju bilješke.", Toast.LENGTH_SHORT).show();
                finish();
            });
            return;
        }

        runOnUiThread(() -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            if (note == null) {
                Toast.makeText(this, "Bilješka više ne postoji.", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            titleInput.setText(note.title);
            contentInput.setText(note.content);
            setEditorEnabled(true);
        });
    }

    private void saveNote() {
        // Čitanje EditText kontrola obavlja se na glavnoj niti.
        String enteredTitle = titleInput.getText().toString().trim();
        String enteredContent = contentInput.getText().toString();

        if (enteredTitle.isEmpty() && enteredContent.trim().isEmpty()) {
            Toast.makeText(this, "Upiši naslov ili sadržaj bilješke.", Toast.LENGTH_SHORT).show();
            return;
        }

        Note note = new Note();
        note.id = noteId;
        note.title = enteredTitle;
        note.content = enteredContent;
        setEditorEnabled(false);
        AppDatabase.executor.execute(() -> saveToDatabase(note));
    }

    private void saveToDatabase(Note note) {
        // Room automatski dodjeljuje ID pri unosu nove bilješke.
        try {
            if (note.id == 0) {
                database.noteDao().insert(note);
            } else {
                database.noteDao().update(note);
            }
        } catch (RuntimeException error) {
            runOnUiThread(() -> showWriteError());
            return;
        }

        runOnUiThread(() -> closeEditor());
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
        setEditorEnabled(false);
        AppDatabase.executor.execute(() -> deleteFromDatabase(note));
    }

    private void deleteFromDatabase(Note note) {
        try {
            database.noteDao().delete(note);
        } catch (RuntimeException error) {
            runOnUiThread(() -> showWriteError());
            return;
        }

        runOnUiThread(() -> closeEditor());
    }

    private void closeEditor() {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        finish();
    }

    private void showWriteError() {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        Toast.makeText(this, "Greška pri promjeni bilješke.", Toast.LENGTH_SHORT).show();
        setEditorEnabled(true);
    }
}
