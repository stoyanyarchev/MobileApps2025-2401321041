package bg.liftlog.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/** Historical snapshot: deleting a plan never deletes completed workouts. */
@Entity(tableName = "workouts")
public class Workout {
    @PrimaryKey(autoGenerate = true) public long id;
    @NonNull public String title = "";
    @NonNull public String exercises = "";
    public long startedAt;
    public long finishedAt;
}
