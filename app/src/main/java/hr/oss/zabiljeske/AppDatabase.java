package hr.oss.zabiljeske;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {Note.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    // Oba Activityja koriste istu instancu baze.
    private static AppDatabase instance;
    // Jedna radna nit izvršava poslove baze redom.
    public static final ExecutorService executor = Executors.newSingleThreadExecutor();

    public abstract NoteDao noteDao();

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                    AppDatabase.class, "notes.db").build();
        }
        return instance;
    }
}
