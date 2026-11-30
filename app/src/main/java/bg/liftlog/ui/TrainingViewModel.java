package bg.liftlog.ui;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import bg.liftlog.data.Exercise;
import bg.liftlog.data.Plan;
import bg.liftlog.data.SetEntry;
import bg.liftlog.data.TrainingRepository;
import bg.liftlog.data.Workout;
import java.util.ArrayList;
import java.util.List;

public final class TrainingViewModel extends ViewModel {
    public final TrainingRepository repository;
    private final MediatorLiveData<Integer> changes = new MediatorLiveData<>(0);
    public List<Plan> plans = new ArrayList<>();
    public List<Exercise> exercises = new ArrayList<>();
    public List<Workout> workouts = new ArrayList<>();
    public List<SetEntry> sets = new ArrayList<>();
    private int revision;
    public boolean loaded;

    public TrainingViewModel(TrainingRepository repository) {
        this.repository = repository;
        changes.addSource(repository.plans, value -> { plans = value; changed(); });
        changes.addSource(repository.exercises, value -> { exercises = value; changed(); });
        changes.addSource(repository.workouts, value -> { workouts = value; loaded = true; changed(); });
        changes.addSource(repository.sets, value -> { sets = value; changed(); });
    }

    private void changed() { changes.setValue(++revision); }
    public LiveData<Integer> changes() { return changes; }

    public Workout workout(long id) {
        for (Workout workout : workouts) {
            if (workout.id == id) { return workout; }
        }
        return null;
    }

    public Workout active() {
        for (Workout workout : workouts) {
            if (workout.finishedAt == 0) { return workout; }
        }
        return null;
    }

    public static final class Factory implements ViewModelProvider.Factory {
        private final TrainingRepository repository;
        public Factory(TrainingRepository repository) { this.repository = repository; }
        @NonNull @Override public <T extends ViewModel> T create(@NonNull Class<T> type) {
            if (!type.isAssignableFrom(TrainingViewModel.class)) {
                throw new IllegalArgumentException("Unknown ViewModel");
            }
            return type.cast(new TrainingViewModel(repository));
        }
    }
}
