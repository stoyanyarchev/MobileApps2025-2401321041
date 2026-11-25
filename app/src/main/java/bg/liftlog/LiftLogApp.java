package bg.liftlog;

import android.app.Application;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.room.Room;
import bg.liftlog.data.LiftDatabase;
import bg.liftlog.data.TrainingRepository;

/** Manual dependency injection: one database and repository per application process. */
public final class LiftLogApp extends Application {
    private TrainingRepository repository;

    @Override public void onCreate() {
        super.onCreate();
        AppCompatDelegate.setDefaultNightMode(getSharedPreferences("settings", MODE_PRIVATE)
                .getInt("theme", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM));
        LiftDatabase database = Room.databaseBuilder(getApplicationContext(), LiftDatabase.class,
                "liftlog.db").build();
        repository = new TrainingRepository(database);
    }

    public TrainingRepository repository() { return repository; }
}
