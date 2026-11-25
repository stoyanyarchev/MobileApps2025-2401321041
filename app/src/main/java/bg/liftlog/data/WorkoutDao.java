package bg.liftlog.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface WorkoutDao {
    @Query("SELECT * FROM plans ORDER BY id") LiveData<List<Plan>> plans();
    @Query("SELECT * FROM exercises ORDER BY id") LiveData<List<Exercise>> exercises();
    @Query("SELECT * FROM workouts ORDER BY startedAt DESC, id DESC") LiveData<List<Workout>> workouts();
    @Query("SELECT * FROM sets ORDER BY id") LiveData<List<SetEntry>> sets();
    @Query("SELECT * FROM exercises WHERE planId = :id ORDER BY id") List<Exercise> exercisesNow(long id);
    @Query("SELECT * FROM plans WHERE id = :id") Plan planNow(long id);
    @Query("SELECT * FROM workouts WHERE finishedAt = 0 LIMIT 1") Workout activeNow();
    @Query("SELECT COUNT(*) FROM sets WHERE workoutId = :id") int setCount(long id);
    @Insert long insert(Plan plan);
    @Insert long insert(Exercise exercise);
    @Insert long insert(Workout workout);
    @Insert long insert(SetEntry entry);
    @Update void update(Plan plan);
    @Update void update(Exercise exercise);
    @Update void update(SetEntry entry);
    @Delete void delete(Plan plan);
    @Delete void delete(Exercise exercise);
    @Delete void delete(Workout workout);
    @Delete void delete(SetEntry entry);
    @Query("UPDATE workouts SET finishedAt = :time WHERE id = :id AND finishedAt = 0") void finish(long id, long time);
}
