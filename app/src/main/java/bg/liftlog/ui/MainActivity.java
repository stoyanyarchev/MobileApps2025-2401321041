package bg.liftlog.ui;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

/** Temporary launcher for the foundation-only import; replaced by the UI in stage 2. */
public final class MainActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        TextView message = new TextView(this);
        int padding = Math.round(24 * getResources().getDisplayMetrics().density);
        message.setPadding(padding, padding, padding, padding);
        message.setTextSize(20);
        message.setText("LiftLog\n\nЕтап 1 от 3: основа на проекта, Room база и логика.\n\n"
                + "Интерфейсът за тренировки ще бъде добавен във втория етап.");
        setContentView(message);
    }
}
