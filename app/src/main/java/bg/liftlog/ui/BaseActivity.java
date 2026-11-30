package bg.liftlog.ui;

import android.os.Bundle;
import android.widget.LinearLayout;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import bg.liftlog.LiftLogApp;
import com.google.android.material.snackbar.Snackbar;

public abstract class BaseActivity extends AppCompatActivity {
    protected TrainingViewModel model;
    protected LinearLayout root;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        model = new ViewModelProvider(this, new TrainingViewModel.Factory(
                ((LiftLogApp) getApplication()).repository())).get(TrainingViewModel.class);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(root);
        boolean light = (getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK) != android.content.res.Configuration.UI_MODE_NIGHT_YES;
        WindowCompat.getInsetsController(getWindow(), root).setAppearanceLightStatusBars(light);
        WindowCompat.getInsetsController(getWindow(), root).setAppearanceLightNavigationBars(light);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        model.repository.errors().observe(this, message -> {
            if (message != null) {
                Snackbar.make(root, message, Snackbar.LENGTH_LONG).show();
                model.repository.clearError();
            }
        });
    }
}
