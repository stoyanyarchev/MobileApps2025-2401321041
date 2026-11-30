package bg.liftlog.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AdapterView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import bg.liftlog.data.Plan;
import bg.liftlog.data.SetEntry;
import bg.liftlog.data.Workout;
import bg.liftlog.domain.TrainingRules;
import bg.liftlog.domain.TrainingStats;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

public final class HomeFragment extends Fragment {
    private LinearLayout content;
    private TrainingViewModel model;
    private String selected = "";

    public static HomeFragment create(int page) {
        HomeFragment fragment = new HomeFragment();
        Bundle args = new Bundle();
        args.putInt("page", page);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable @Override public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle state) {
        if (state != null) { selected = state.getString("selected", ""); }
        ScrollView scroll = new ScrollView(requireContext());
        scroll.setFillViewport(true);
        content = Ui.column(requireContext());
        scroll.addView(content);
        return scroll;
    }

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle state) {
        model = new ViewModelProvider(requireActivity()).get(TrainingViewModel.class);
        model.changes().observe(getViewLifecycleOwner(), revision -> render());
    }

    @Override public void onSaveInstanceState(@NonNull Bundle state) {
        super.onSaveInstanceState(state);
        state.putString("selected", selected);
    }

    @Override public void onDestroyView() {
        super.onDestroyView();
        content = null;
    }

    private void render() {
        content.removeAllViews();
        int page = requireArguments().getInt("page");
        if (page == 0) { plans(); }
        else if (page == 1) { history(); }
        else { progress(); }
    }

    private void plans() {
        Ui.text(content, "Твоят следващ\nличен рекорд.", 32, true);
        Ui.text(content, "Подготви плана. Запиши сериите. Виж напредъка.", 16, false);
        Workout active = model.active();
        if (active != null) {
            LinearLayout card = Ui.card(content);
            Ui.text(card, "В ПРОЦЕС", 12, true);
            Ui.text(card, active.title, 23, true);
            Ui.text(card, "Записаното е запазено — продължи оттук.", 15, false);
            Ui.button(card, "Продължи тренировката", true, () -> open(active.id, false));
        }
        Ui.button(content, "+ Нов план", true, () -> Ui.nameDialog(requireContext(), "Нов план", "",
                name -> model.repository.savePlan(0, name)));
        Ui.text(content, "МОИТЕ ПЛАНОВЕ  /  " + model.plans.size(), 13, true);
        if (model.plans.isEmpty()) {
            Ui.empty(content, "Започни със своя план", "Например „Горна част“. Добави упражнения и стартирай първата си тренировка.");
        }
        for (Plan plan : model.plans) {
            LinearLayout card = Ui.card(content);
            Ui.text(card, plan.name, 24, true);
            long count = model.exercises.stream().filter(exercise -> exercise.planId == plan.id).count();
            Ui.text(card, count + " упражнения • твоето темпо", 15, false);
            Ui.button(card, "Отвори плана", false, () -> open(plan.id, true));
        }
    }

    private void history() {
        Ui.text(content, "Вложеното усилие\nостава тук.", 30, true);
        long count = model.workouts.stream().filter(workout -> workout.finishedAt > 0).count();
        Ui.text(content, count + " завършени тренировки", 17, false);
        if (count == 0) {
            Ui.empty(content, "Първата е пред теб", "Завърши тренировка, за да видиш сериите и резултатите си тук.");
        }
        for (Workout workout : model.workouts) {
            if (workout.finishedAt == 0) { continue; }
            LinearLayout card = Ui.card(content);
            Ui.text(card, Ui.date(workout.startedAt), 13, false);
            Ui.text(card, workout.title, 23, true);
            List<SetEntry> sets = TrainingStats.setsFor(model.sets, workout.id);
            Ui.text(card, sets.size() + " серии  •  " + TrainingRules.number(TrainingStats.volume(sets)) + " кг обем", 16, false);
            Ui.button(card, "Виж тренировката", false, () -> open(workout.id, false));
        }
    }

    private void progress() {
        Ui.text(content, "Ти срещу\nпредишното ти аз.", 30, true);
        Ui.text(content, "Най-тежката серия за всяка завършена тренировка.", 16, false);
        TreeMap<String, String> names = new TreeMap<>();
        for (SetEntry entry : model.sets) {
            Workout workout = model.workout(entry.workoutId);
            if (workout != null && workout.finishedAt > 0) {
                names.put(TrainingRules.key(entry.exercise), entry.exercise);
            }
        }
        if (names.isEmpty()) {
            Ui.empty(content, "Прогресът започва с една серия", "След първата завършена тренировка тук ще се появят графика и лични рекорди.");
            return;
        }
        List<String> options = new ArrayList<>(names.values());
        if (!options.contains(selected)) { selected = options.get(0); }
        Ui.text(content, "Упражнение", 14, true);
        Spinner spinner = new Spinner(requireContext());
        spinner.setContentDescription("Избери упражнение за прогрес");
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, options);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        content.addView(spinner, new LinearLayout.LayoutParams(-1, Ui.dp(requireContext(), 56)));
        spinner.setSelection(options.indexOf(selected));
        LinearLayout detail = new LinearLayout(requireContext());
        detail.setOrientation(LinearLayout.VERTICAL);
        content.addView(detail);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selected = options.get(position);
                drawProgress(detail);
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        });
        drawProgress(detail);
    }

    private void drawProgress(LinearLayout detail) {
        detail.removeAllViews();
        List<TrainingStats.Point> points = TrainingStats.progress(model.workouts, model.sets, selected);
        TrainingStats.Point best = TrainingStats.best(points);
        if (best == null) { return; }
        LinearLayout record = Ui.card(detail);
        Ui.text(record, "ЛИЧЕН РЕКОРД • НАЙ-ГОЛЯМА ТЕЖЕСТ", 12, true);
        Ui.text(record, TrainingRules.number(best.weight) + " кг × " + best.reps, 34, true);
        Ui.text(record, Ui.date(best.time), 14, false);
        ProgressChart chart = new ProgressChart(requireContext(), points);
        detail.addView(chart, new LinearLayout.LayoutParams(-1, Ui.dp(requireContext(), 230)));
        Ui.text(detail, "Сравнявай и повторенията. По-голямата тежест сама по себе си не доказва повече сила. 0 кг означава собствено тегло.", 14, false);
        for (int i = points.size() - 1; i >= 0; i--) {
            TrainingStats.Point point = points.get(i);
            LinearLayout row = Ui.card(detail);
            Ui.text(row, Ui.date(point.time), 14, false);
            Ui.text(row, TrainingRules.number(point.weight) + " кг × " + point.reps, 23, true);
            Ui.text(row, "Обем: " + TrainingRules.number(point.volume) + " кг", 14, false);
        }
    }

    private void open(long id, boolean plan) { ((MainActivity) requireActivity()).open(id, plan); }
}
