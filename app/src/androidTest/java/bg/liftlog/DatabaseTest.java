package bg.liftlog;

import android.content.Context;
import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import bg.liftlog.data.Exercise;
import bg.liftlog.data.LiftDatabase;
import bg.liftlog.data.Plan;
import bg.liftlog.data.SetEntry;
import bg.liftlog.data.Workout;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class DatabaseTest {
    @Test public void fullCrudSurvivesDatabaseReopenAndCascadesSafely() {
        Context context = ApplicationProvider.getApplicationContext();
        String name = "database-test.db";
        context.deleteDatabase(name);
        LiftDatabase database = Room.databaseBuilder(context, LiftDatabase.class, name).build();
        Plan plan = new Plan();
        plan.name = "Initial";
        plan.id = database.dao().insert(plan);
        plan.name = "Updated";
        database.dao().update(plan);
        Exercise exercise = new Exercise();
        exercise.planId = plan.id;
        exercise.name = "Bench";
        exercise.id = database.dao().insert(exercise);
        Workout workout = new Workout();
        workout.title = plan.name;
        workout.exercises = exercise.name;
        workout.startedAt = 1000;
        workout.id = database.dao().insert(workout);
        SetEntry entry = new SetEntry();
        entry.workoutId = workout.id;
        entry.exercise = exercise.name;
        entry.weight = 40;
        entry.reps = 10;
        entry.id = database.dao().insert(entry);
        database.close();
        database = Room.databaseBuilder(context, LiftDatabase.class, name).build();
        try {
            assertEquals("Updated", database.dao().planNow(plan.id).name);
            assertEquals(1, database.dao().setCount(workout.id));
            assertNotNull(database.dao().activeNow());
            database.dao().delete(plan);
            assertNull(database.dao().planNow(plan.id));
            assertTrue(database.dao().exercisesNow(plan.id).isEmpty());
            assertEquals(1, database.dao().setCount(workout.id));
            database.dao().finish(workout.id, 2000);
            assertNull(database.dao().activeNow());
            database.dao().delete(workout);
            assertEquals(0, database.dao().setCount(workout.id));
        } finally {
            database.close();
            context.deleteDatabase(name);
        }
    }
}
