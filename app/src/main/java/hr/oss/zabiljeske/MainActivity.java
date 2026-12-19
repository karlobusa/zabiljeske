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
        RecyclerView list = findViewById(R.id.notes);
        list.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NoteAdapter(id -> {
            Intent intent = new Intent(this, NoteActivity.class);
            intent.putExtra(NoteActivity.EXTRA_ID, id);
            startActivity(intent);
        });
        list.setAdapter(adapter);

        findViewById(R.id.add).setOnClickListener(view ->
                startActivity(new Intent(this, NoteActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        AppDatabase.executor.execute(() -> {
            try {
                List<Note> notes = database.noteDao().getAll();
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    adapter.showNotes(notes);
                    status.setText(notes.isEmpty() ? "Nema još bilježaka."
                            : "Broj bilježaka: " + notes.size());
                });
            } catch (RuntimeException error) {
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    status.setText("Dohvat bilježaka nije uspio.");
                    Toast.makeText(this, "Greška pri čitanju baze.", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }
}
