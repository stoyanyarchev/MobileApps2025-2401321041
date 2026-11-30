package bg.liftlog.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import bg.liftlog.R;
import bg.liftlog.data.Exercise;
import bg.liftlog.data.Plan;
import bg.liftlog.data.SetEntry;
import bg.liftlog.data.Workout;
import bg.liftlog.domain.TrainingRules;
import bg.liftlog.domain.TrainingStats;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import java.util.List;
import java.util.Locale;

public final class WorkoutActivity extends BaseActivity {
    private LinearLayout content;
    private long planId;
    private long workoutId;
    private boolean starting;
    private boolean finishing;
    private boolean deleting;
    private TextView timerLabel;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable ticker = new Runnable() {
        @Override public void run() {
            updateTimer();
            handler.postDelayed(this, 1000);
        }
    };

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        planId = getIntent().getLongExtra("plan", 0);
        workoutId = state == null ? getIntent().getLongExtra("workout", 0) : state.getLong("workout");
        starting = state != null && state.getBoolean("starting");
        MaterialToolbar toolbar = new MaterialToolbar(this);
        toolbar.setTitle("LiftLog / тренировка");
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        toolbar.setNavigationContentDescription("Назад");
        toolbar.setNavigationOnClickListener(view -> finish());
        root.addView(toolbar);
        ScrollView scroll = new ScrollView(this);
        content = Ui.column(this);
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        model.changes().observe(this, revision -> {
            if (starting && model.active() != null) {
                workoutId = model.active().id;
                starting = false;
            }
            if (finishing && model.workout(workoutId) != null && model.workout(workoutId).finishedAt > 0) {
                getSharedPreferences("timer", MODE_PRIVATE).edit().clear().apply();
                finishing = false;
            }
            render();
        });
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        state.putLong("workout", workoutId);
        state.putBoolean("starting", starting);
        super.onSaveInstanceState(state);
    }

    @Override protected void onStart() { super.onStart(); handler.post(ticker); }
    @Override protected void onStop() { handler.removeCallbacks(ticker); super.onStop(); }

    private void render() {
        content.removeAllViews();
        timerLabel = null;
        if (workoutId > 0) { renderWorkout(); } else { renderPlan(); }
    }

    private void renderPlan() {
        Plan selected = null;
        for (Plan plan : model.plans) {
            if (plan.id == planId) { selected = plan; }
        }
        if (selected == null) {
            if (deleting) { finish(); }
            return;
        }
        Plan plan = selected;
        Ui.text(content, "ТРЕНИРОВЪЧЕН ПЛАН", 12, true);
        Ui.text(content, plan.name, 32, true);
        Ui.text(content, "Упражненията са твоят маршрут. Реалните серии се записват след старт.", 16, false);
        Ui.button(content, "Започни тренировка", true, () -> {
            if (model.active() != null) {
                workoutId = model.active().id;
                render();
            } else if (model.exercises.stream().noneMatch(exercise -> exercise.planId == planId)) {
                new MaterialAlertDialogBuilder(this).setMessage("Добави поне едно упражнение.")
                        .setPositiveButton("Добре", null).show();
            } else {
                starting = true;
                model.repository.start(planId);
            }
        });
        Ui.button(content, "+ Добави упражнение", false, () -> Ui.nameDialog(this, "Ново упражнение", "",
                name -> model.repository.saveExercise(0, planId, name)));
        int count = 0;
        for (Exercise exercise : model.exercises) {
            if (exercise.planId != planId) { continue; }
            LinearLayout card = Ui.card(content);
            Ui.text(card, String.format(Locale.getDefault(), "%02d  /  %s", ++count, exercise.name), 21, true);
            Ui.button(card, "Редактирай упражнение", false, () -> Ui.nameDialog(this, "Редакция", exercise.name,
                    name -> model.repository.saveExercise(exercise.id, planId, name)));
            Ui.button(card, "Премахни упражнение", false, () -> Ui.confirm(this,
                    "Премахване от плана? Историята остава.", () -> model.repository.delete(exercise)));
        }
        if (count == 0) { Ui.empty(content, "Какво тренираш днес?", "Добави например „Лежанка“, „Клек“ или „Набирания“."); }
        Ui.button(content, "Преименувай план", false, () -> Ui.nameDialog(this, "Име на плана", plan.name,
                name -> model.repository.savePlan(plan.id, name)));
        Ui.button(content, "Изтрий план", false, () -> Ui.confirm(this,
                "Планът и упражненията му ще бъдат изтрити. Записаните тренировки остават.", () -> {
                    deleting = true;
                    model.repository.delete(plan);
                }));
    }

    private void renderWorkout() {
        Workout workout = model.workout(workoutId);
        if (workout == null) {
            if (model.loaded) { finish(); }
            return;
        }
        boolean complete = workout.finishedAt > 0;
        Ui.text(content, complete ? "ЗАВЪРШЕНА ТРЕНИРОВКА" : "В ПРОЦЕС • ЗАПАЗВА СЕ АВТОМАТИЧНО", 12, true);
        Ui.text(content, workout.title, 32, true);
        Ui.text(content, Ui.date(workout.startedAt), 15, false);
        List<SetEntry> entries = TrainingStats.setsFor(model.sets, workoutId);
        LinearLayout summary = Ui.card(content);
        Ui.text(summary, entries.size() + " серии  /  " + TrainingRules.number(TrainingStats.volume(entries)) + " кг", 26, true);
        Ui.text(summary, "Общ обем = тежест × повторения за всички серии.", 14, false);
        if (!complete) {
            timerLabel = Ui.text(summary, "Почивка между сериите", 19, true);
            Ui.button(summary, "Почивка 90 сек", false, () -> {
                getSharedPreferences("timer", MODE_PRIVATE).edit().putLong("deadline", System.currentTimeMillis() + 90000)
                        .putLong("workout", workoutId).apply();
                updateTimer();
            });
            Ui.button(summary, "Нулирай таймера", false, () -> {
                getSharedPreferences("timer", MODE_PRIVATE).edit().clear().apply();
                updateTimer();
            });
            updateTimer();
        }
        for (String exercise : workout.exercises.split("\n")) {
            LinearLayout card = Ui.card(content);
            Ui.text(card, exercise, 23, true);
            List<TrainingStats.Point> past = TrainingStats.progress(model.workouts, model.sets, exercise);
            TrainingStats.Point last = null;
            for (TrainingStats.Point point : past) {
                if (point.workoutId != workoutId && point.time <= workout.startedAt) { last = point; }
            }
            Ui.text(card, last == null ? "Първа записана тренировка за това упражнение."
                    : "Предишен резултат: " + TrainingRules.number(last.weight) + " кг × " + last.reps, 15, false);
            int index = 0;
            for (SetEntry entry : entries) {
                if (!entry.exercise.equals(exercise)) { continue; }
                Ui.text(card, "Серия " + (++index) + "    " + TrainingRules.number(entry.weight) + " кг × " + entry.reps, 19, true);
                Ui.button(card, "Редактирай серия " + index, false, () -> setDialog(exercise, entry));
                Ui.button(card, "Изтрий серия " + index, false, () -> Ui.confirm(this,
                        "Тази серия ще бъде премахната и от статистиката.", () -> model.repository.delete(entry)));
            }
            Ui.button(card, "+ Запиши серия · " + exercise, true, () -> setDialog(exercise, null));
        }
        if (!complete) {
            Ui.button(content, "Завърши тренировката", true, () -> {
                if (entries.isEmpty()) {
                    new MaterialAlertDialogBuilder(this).setMessage("Запиши поне една серия.")
                            .setPositiveButton("Добре", null).show();
                    return;
                }
                new MaterialAlertDialogBuilder(this).setTitle("Готово за днес?")
                        .setMessage("Тренировката ще влезе в историята и прогреса ти.")
                        .setNegativeButton("Още тренирам", null).setPositiveButton("Завърши", (dialog, which) -> {
                            finishing = true;
                            model.repository.finish(workoutId);
                        }).show();
            });
        } else {
            Ui.button(content, "Сподели тренировката", true, () -> {
                Intent send = new Intent(Intent.ACTION_SEND).setType("text/plain")
                        .putExtra(Intent.EXTRA_TEXT, TrainingStats.share(workout, model.sets));
                startActivity(Intent.createChooser(send, "Сподели своята тренировка"));
            });
        }
        Ui.button(content, "Изтрий тренировката", false, () -> Ui.confirm(this,
                "Всички серии от тази тренировка ще бъдат изтрити. Това действие е необратимо.", () -> {
                    getSharedPreferences("timer", MODE_PRIVATE).edit().clear().apply();
                    model.repository.delete(workout);
                }));
    }

    private void setDialog(String exercise, SetEntry existing) {
        LinearLayout body = Ui.column(this);
        TextInputEditText weight = Ui.field(body, "Тежест (кг)", existing == null ? "" : TrainingRules.number(existing.weight),
                InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL, R.id.weight_input);
        TextInputEditText reps = Ui.field(body, "Повторения", existing == null ? "" : String.valueOf(existing.reps),
                InputType.TYPE_CLASS_NUMBER, R.id.reps_input);
        Ui.text(body, "За упражнения със собствено тегло запиши 0 кг.", 14, false);
        androidx.appcompat.app.AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(exercise).setView(body).setNegativeButton("Отказ", null)
                .setPositiveButton("Запази серия", null).create();
        dialog.setOnShowListener(ignored -> dialog.getButton(-1).setOnClickListener(view -> {
            try {
                TrainingRules.weight(weight.getText().toString());
            } catch (IllegalArgumentException error) { weight.setError(error.getMessage()); return; }
            try {
                TrainingRules.reps(reps.getText().toString());
            } catch (IllegalArgumentException error) { reps.setError(error.getMessage()); return; }
            model.repository.saveSet(existing == null ? 0 : existing.id, workoutId, exercise,
                    weight.getText().toString(), reps.getText().toString());
            dialog.dismiss();
        }));
        dialog.show();
    }

    private void updateTimer() {
        if (timerLabel == null) { return; }
        long deadline = getSharedPreferences("timer", MODE_PRIVATE).getLong("deadline", 0);
        long owner = getSharedPreferences("timer", MODE_PRIVATE).getLong("workout", 0);
        if (deadline == 0 || owner != workoutId) { timerLabel.setText("Почивка между сериите"); return; }
        long seconds = TrainingRules.remainingSeconds(deadline, System.currentTimeMillis());
        timerLabel.setText(seconds == 0 ? "Готово за следващата серия!" : String.format(Locale.getDefault(),
                "Почивка  %02d:%02d", seconds / 60, seconds % 60));
    }
}
