package bg.liftlog.data;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import bg.liftlog.domain.TrainingRules;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Application-scoped repository: all disk writes run on a single background executor. */
public final class TrainingRepository {
    private final LiftDatabase database;
    private final WorkoutDao dao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final MutableLiveData<String> error = new MutableLiveData<>();
    public final LiveData<List<Plan>> plans;
    public final LiveData<List<Exercise>> exercises;
    public final LiveData<List<Workout>> workouts;
    public final LiveData<List<SetEntry>> sets;

    public TrainingRepository(LiftDatabase database) {
        this.database = database;
        dao = database.dao();
        plans = dao.plans();
        exercises = dao.exercises();
        workouts = dao.workouts();
        sets = dao.sets();
    }

    public LiveData<String> errors() { return error; }
    public void clearError() { error.setValue(null); }

    private void write(Runnable operation) {
        executor.execute(() -> {
            try {
                operation.run();
            } catch (IllegalArgumentException failure) {
                error.postValue(failure.getMessage());
            } catch (RuntimeException failure) {
                error.postValue("Неуспешен запис. Опитай отново; провери свободното място.");
            }
        });
    }

    public void savePlan(long id, String name) {
        write(() -> {
            Plan plan = new Plan();
            plan.id = id;
            plan.name = TrainingRules.name(name);
            if (id == 0) { dao.insert(plan); } else { dao.update(plan); }
        });
    }

    public void saveExercise(long id, long planId, String name) {
        write(() -> database.runInTransaction(() -> {
            String clean = TrainingRules.name(name);
            for (Exercise existing : dao.exercisesNow(planId)) {
                if (existing.id != id && TrainingRules.key(existing.name).equals(TrainingRules.key(clean))) {
                    throw new IllegalArgumentException("Това упражнение вече е в плана.");
                }
            }
            Exercise exercise = new Exercise();
            exercise.id = id;
            exercise.planId = planId;
            exercise.name = clean;
            if (id == 0) { dao.insert(exercise); } else { dao.update(exercise); }
        }));
    }

    public void start(long planId) {
        write(() -> database.runInTransaction(() -> {
            if (dao.activeNow() != null) {
                throw new IllegalArgumentException("Първо завърши или изтрий текущата тренировка.");
            }
            Plan plan = dao.planNow(planId);
            List<Exercise> exercises = dao.exercisesNow(planId);
            if (plan == null || exercises.isEmpty()) {
                throw new IllegalArgumentException("Добави поне едно упражнение в плана.");
            }
            Workout workout = new Workout();
            workout.title = plan.name;
            workout.startedAt = System.currentTimeMillis();
            StringBuilder names = new StringBuilder();
            for (Exercise exercise : exercises) {
                if (names.length() > 0) { names.append('\n'); }
                names.append(exercise.name);
            }
            workout.exercises = names.toString();
            dao.insert(workout);
        }));
    }

    public void saveSet(long id, long workoutId, String exercise, String weight, String reps) {
        write(() -> {
            SetEntry entry = new SetEntry();
            entry.id = id;
            entry.workoutId = workoutId;
            entry.exercise = TrainingRules.name(exercise);
            entry.weight = TrainingRules.weight(weight);
            entry.reps = TrainingRules.reps(reps);
            if (id == 0) { dao.insert(entry); } else { dao.update(entry); }
        });
    }

    public void finish(long id) {
        write(() -> database.runInTransaction(() -> {
            if (dao.setCount(id) == 0) {
                throw new IllegalArgumentException("Запиши поне една серия, преди да завършиш.");
            }
            dao.finish(id, System.currentTimeMillis());
        }));
    }

    public void delete(Plan plan) { write(() -> dao.delete(plan)); }
    public void delete(Exercise exercise) { write(() -> dao.delete(exercise)); }
    public void delete(Workout workout) { write(() -> dao.delete(workout)); }
    public void delete(SetEntry entry) { write(() -> dao.delete(entry)); }
}
