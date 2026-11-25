package bg.liftlog.domain;

import bg.liftlog.data.SetEntry;
import bg.liftlog.data.Workout;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Calculations use completed workouts only; active drafts never affect records. */
public final class TrainingStats {
    private TrainingStats() { }

    public static List<SetEntry> setsFor(List<SetEntry> sets, long workoutId) {
        List<SetEntry> result = new ArrayList<>();
        for (SetEntry entry : sets) {
            if (entry.workoutId == workoutId) {
                result.add(entry);
            }
        }
        return result;
    }

    public static double volume(List<SetEntry> sets) {
        double result = 0;
        for (SetEntry entry : sets) {
            result += entry.weight * entry.reps;
        }
        return result;
    }

    public static List<Point> progress(List<Workout> workouts, List<SetEntry> sets, String exercise) {
        Map<Long, Point> points = new HashMap<>();
        for (Workout workout : workouts) {
            if (workout.finishedAt > 0) {
                points.put(workout.id, new Point(workout.id, workout.startedAt));
            }
        }
        String key = TrainingRules.key(exercise);
        for (SetEntry entry : sets) {
            Point point = points.get(entry.workoutId);
            if (point != null && TrainingRules.key(entry.exercise).equals(key)) {
                if (!point.hasSets || entry.weight > point.weight
                        || (entry.weight == point.weight && entry.reps > point.reps)) {
                    point.weight = entry.weight;
                    point.reps = entry.reps;
                }
                point.hasSets = true;
                point.volume += entry.weight * entry.reps;
            }
        }
        List<Point> result = new ArrayList<>();
        for (Point point : points.values()) {
            if (point.hasSets) {
                result.add(point);
            }
        }
        result.sort(Comparator.comparingLong((Point p) -> p.time).thenComparingLong(p -> p.workoutId));
        return result;
    }

    public static Point best(List<Point> points) {
        Point result = null;
        for (Point point : points) {
            if (result == null || point.weight > result.weight
                    || (point.weight == result.weight && point.reps > result.reps)) {
                result = point;
            }
        }
        return result;
    }

    public static String share(Workout workout, List<SetEntry> sets) {
        StringBuilder result = new StringBuilder("LiftLog • ").append(workout.title).append('\n');
        for (SetEntry entry : setsFor(sets, workout.id)) {
            result.append(entry.exercise).append(": ").append(TrainingRules.number(entry.weight))
                    .append(" кг × ").append(entry.reps).append('\n');
        }
        return result.append("Обем: ").append(TrainingRules.number(volume(setsFor(sets, workout.id))))
                .append(" кг\nВсяка тренировка е крачка напред.").toString();
    }

    public static final class Point {
        public final long workoutId;
        public final long time;
        public double weight;
        public int reps;
        public double volume;
        private boolean hasSets;

        public Point(long workoutId, long time) {
            this.workoutId = workoutId;
            this.time = time;
        }
    }
}
