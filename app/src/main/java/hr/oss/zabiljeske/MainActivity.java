package hr.oss.zabiljeske;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MainActivity extends AppCompatActivity {
    private AppDatabase database;
    private NoteAdapter adapter;
    private TextView status;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);

        database = AppDatabase.getInstance(this);
        status = findViewById(R.id.status);

        RecyclerView noteList = findViewById(R.id.notes);
        noteList.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NoteAdapter(id -> openNote(id));
        noteList.setAdapter(adapter);

        // ID 0 označava novu bilješku.
        findViewById(R.id.add).setOnClickListener(view -> openNote(0));
    }

    private void openNote(long noteId) {
        Intent intent = new Intent(this, NoteActivity.class);
        intent.putExtra(NoteActivity.EXTRA_ID, noteId);
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Učitaj bilješke i pri povratku iz uređivača.
        AppDatabase.executor.execute(() -> loadNotes());
    }

    private void loadNotes() {
        // Ova se metoda izvršava na radnoj niti.
        List<Note> notes;
        try {
            notes = database.noteDao().getAll();
        } catch (RuntimeException error) {
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                status.setText("Dohvat bilježaka nije uspio.");
                Toast.makeText(this, "Greška pri čitanju baze.", Toast.LENGTH_SHORT).show();
            });
            return;
        }

        // Prikaz rezultata izvršava se na glavnoj niti.
        runOnUiThread(() -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            adapter.showNotes(notes);
            if (notes.isEmpty()) {
                status.setText("Nema još bilježaka.");
            } else {
                status.setText("Broj bilježaka: " + notes.size());
            }
        });
    }
}
