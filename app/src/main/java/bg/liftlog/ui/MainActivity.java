package bg.liftlog.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import androidx.appcompat.app.AppCompatDelegate;
import bg.liftlog.R;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public final class MainActivity extends BaseActivity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        MaterialToolbar toolbar = new MaterialToolbar(this);
        toolbar.setTitle("LiftLog");
        toolbar.setSubtitle("Всяка серия има значение.");
        toolbar.getMenu().add("Тема").setShowAsAction(2);
        toolbar.setOnMenuItemClickListener(item -> {
            String[] labels = {"Според устройството", "Светла", "Тъмна"};
            int[] modes = {AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM, AppCompatDelegate.MODE_NIGHT_NO,
                    AppCompatDelegate.MODE_NIGHT_YES};
            int current = getSharedPreferences("settings", MODE_PRIVATE).getInt("theme", modes[0]);
            int selected = current == modes[1] ? 1 : current == modes[2] ? 2 : 0;
            new MaterialAlertDialogBuilder(this).setTitle("Външен вид").setSingleChoiceItems(labels, selected,
                    (dialog, which) -> {
                        getSharedPreferences("settings", MODE_PRIVATE).edit().putInt("theme", modes[which]).apply();
                        dialog.dismiss();
                        AppCompatDelegate.setDefaultNightMode(modes[which]);
                    }).setNegativeButton("Затвори", null).show();
            return true;
        });
        root.addView(toolbar);
        FrameLayout host = new FrameLayout(this);
        host.setId(R.id.fragment_host);
        root.addView(host, new LinearLayout.LayoutParams(-1, 0, 1));
        BottomNavigationView navigation = new BottomNavigationView(this);
        navigation.getMenu().add(0, R.id.nav_plans, 0, "Планове").setIcon(R.drawable.ic_plan);
        navigation.getMenu().add(0, R.id.nav_history, 1, "История").setIcon(R.drawable.ic_history);
        navigation.getMenu().add(0, R.id.nav_progress, 2, "Прогрес").setIcon(R.drawable.ic_progress);
        navigation.setOnItemSelectedListener(item -> {
            int page = item.getItemId() == R.id.nav_history ? 1 : item.getItemId() == R.id.nav_progress ? 2 : 0;
            getSupportFragmentManager().beginTransaction().replace(R.id.fragment_host, HomeFragment.create(page)).commit();
            return true;
        });
        root.addView(navigation);
        if (state == null) { navigation.setSelectedItemId(R.id.nav_plans); }
        else { navigation.setSelectedItemId(state.getInt("navigation", R.id.nav_plans)); }
        navigation.setTag("navigation");
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        BottomNavigationView navigation = root.findViewWithTag("navigation");
        state.putInt("navigation", navigation.getSelectedItemId());
        super.onSaveInstanceState(state);
    }

    public void open(long id, boolean plan) {
        startActivity(new Intent(this, WorkoutActivity.class).putExtra(plan ? "plan" : "workout", id));
    }
}
