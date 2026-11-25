package bg.liftlog.data;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "sets", foreignKeys = @ForeignKey(entity = Workout.class,
        parentColumns = "id", childColumns = "workoutId", onDelete = ForeignKey.CASCADE),
        indices = @Index("workoutId"))
public class SetEntry {
    @PrimaryKey(autoGenerate = true) public long id;
    public long workoutId;
    @NonNull public String exercise = "";
    public double weight;
    public int reps;
}
