package bg.liftlog.data;

import androidx.room.Database;
import androidx.room.RoomDatabase;

@Database(entities = {Plan.class, Exercise.class, Workout.class, SetEntry.class}, version = 1, exportSchema = true)
public abstract class LiftDatabase extends RoomDatabase {
    public abstract WorkoutDao dao();
}
