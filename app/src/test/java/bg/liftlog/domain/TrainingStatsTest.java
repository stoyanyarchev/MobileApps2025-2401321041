package bg.liftlog.domain;

import bg.liftlog.data.SetEntry;
import bg.liftlog.data.Workout;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class TrainingStatsTest {
    private Workout workout(long id, long time, boolean finished) {
        Workout workout = new Workout();
        workout.id = id;
        workout.startedAt = time;
        workout.finishedAt = finished ? time + 100 : 0;
        workout.title = "Горна част";
        return workout;
    }

    private SetEntry set(long workoutId, String name, double weight, int reps) {
        SetEntry set = new SetEntry();
        set.workoutId = workoutId;
        set.exercise = name;
        set.weight = weight;
        set.reps = reps;
        return set;
    }

    @Test public void emptyDataHasNoRecordsOrVolume() {
        assertEquals(0, TrainingStats.volume(List.of()), 0.001);
        assertTrue(TrainingStats.progress(List.of(), List.of(), "Лежанка").isEmpty());
        assertNull(TrainingStats.best(List.of()));
    }

    @Test public void volumeSumsIndividualSets() {
        assertEquals(760, TrainingStats.volume(List.of(set(1, "Лежанка", 40, 10),
                set(1, "Лежанка", 45, 8), set(1, "Лицеви опори", 0, 20))), 0.001);
    }

    @Test public void setsAreFilteredByWorkout() {
        List<SetEntry> sets = List.of(set(1, "Клек", 50, 5), set(2, "Клек", 60, 5));
        assertEquals(1, TrainingStats.setsFor(sets, 1).size());
        assertEquals(50, TrainingStats.setsFor(sets, 1).get(0).weight, 0.001);
        assertTrue(TrainingStats.setsFor(sets, 3).isEmpty());
    }

    @Test public void activeAndUnrelatedWorkoutsNeverAffectRecords() {
        List<Workout> workouts = List.of(workout(1, 1000, true), workout(2, 2000, false), workout(3, 3000, true));
        List<SetEntry> sets = List.of(set(1, "Лежанка", 40, 10), set(2, "Лежанка", 100, 10),
                set(3, "Клек", 120, 5), set(999, "Лежанка", 200, 1));
        List<TrainingStats.Point> result = TrainingStats.progress(workouts, sets, "лежанка");
        assertEquals(1, result.size());
        assertEquals(40, TrainingStats.best(result).weight, 0.001);
    }

    @Test public void pointsAreOrderedByTimeAndId() {
        List<Workout> workouts = List.of(workout(3, 2000, true), workout(2, 2000, true), workout(1, 1000, true));
        List<SetEntry> sets = List.of(set(3, "Клек", 70, 5), set(2, "Клек", 65, 5), set(1, "Клек", 60, 5));
        List<TrainingStats.Point> points = TrainingStats.progress(workouts, sets, "Клек");
        assertEquals(1, points.get(0).workoutId);
        assertEquals(2, points.get(1).workoutId);
        assertEquals(3, points.get(2).workoutId);
        assertEquals(70, TrainingStats.best(points).weight, 0.001);
    }

    @Test public void tiesPreferMoreRepetitionsAndVolumeIncludesAllSets() {
        List<TrainingStats.Point> points = TrainingStats.progress(List.of(workout(1, 1000, true)),
                List.of(set(1, "Клек", 50, 5), set(1, "Клек", 50, 8), set(1, "Клек", 40, 12),
                        set(1, "Клек", 50, 3)), "Клек");
        assertEquals(8, points.get(0).reps);
        assertEquals(1280, points.get(0).volume, 0.001);
    }

    @Test public void bodyweightSetsStillProduceProgressPoints() {
        List<TrainingStats.Point> points = TrainingStats.progress(List.of(workout(1, 1000, true)),
                List.of(set(1, "Набирания", 0, 8)), "Набирания");
        assertEquals(1, points.size());
        assertEquals(8, points.get(0).reps);
    }

    @Test public void recordTiePrefersRepetitionsButNeverLighterSet() {
        List<TrainingStats.Point> points = TrainingStats.progress(
                List.of(workout(1, 1000, true), workout(2, 2000, true), workout(3, 3000, true), workout(4, 4000, true)),
                List.of(set(1, "Клек", 50, 5), set(2, "Клек", 50, 8), set(3, "Клек", 40, 12), set(4, "Клек", 50, 3)), "Клек");
        assertEquals(2, TrainingStats.best(points).workoutId);
    }

    @Test public void shareIncludesOnlySelectedWorkoutAndCorrectVolume() {
        String text = TrainingStats.share(workout(1, 1000, true),
                List.of(set(1, "Лежанка", 40, 10), set(2, "Клек", 100, 10)));
        assertTrue(text.contains("Горна част"));
        assertTrue(text.contains("40 кг × 10"));
        assertTrue(text.contains("400 кг"));
        assertTrue(!text.contains("Клек"));
    }
}
