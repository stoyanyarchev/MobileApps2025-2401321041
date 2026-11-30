package bg.liftlog.ui;

import android.content.Context;
import android.graphics.Typeface;
import android.text.InputType;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import bg.liftlog.domain.TrainingRules;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class Ui {
    private Ui() { }
    public interface TextAction { void accept(String value); }
    public static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    public static LinearLayout column(Context context) {
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(context, 20);
        layout.setPadding(pad, pad, pad, pad);
        return layout;
    }

    public static TextView text(LinearLayout parent, String value, int size, boolean bold) {
        TextView text = new TextView(parent.getContext());
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(MaterialColors.getColor(parent, com.google.android.material.R.attr.colorOnSurface));
        if (bold) { text.setTypeface(null, Typeface.BOLD); }
        text.setPadding(0, dp(parent.getContext(), 5), 0, dp(parent.getContext(), 8));
        parent.addView(text);
        return text;
    }

    public static MaterialButton button(LinearLayout parent, String label, boolean primary, Runnable action) {
        MaterialButton button = new MaterialButton(parent.getContext(), null, primary
                ? com.google.android.material.R.attr.materialButtonStyle
                : com.google.android.material.R.attr.materialButtonOutlinedStyle);
        button.setText(label);
        button.setAllCaps(false);
        button.setMinHeight(dp(parent.getContext(), 52));
        button.setCornerRadius(dp(parent.getContext(), 16));
        button.setOnClickListener(view -> action.run());
        parent.addView(button, new LinearLayout.LayoutParams(-1, -2));
        return button;
    }

    public static LinearLayout card(LinearLayout parent) {
        MaterialCardView card = new MaterialCardView(parent.getContext());
        card.setRadius(dp(parent.getContext(), 22));
        card.setCardElevation(0);
        card.setStrokeWidth(dp(parent.getContext(), 1));
        card.setStrokeColor(MaterialColors.getColor(parent, com.google.android.material.R.attr.colorOutlineVariant));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(0, dp(parent.getContext(), 8), 0, dp(parent.getContext(), 8));
        parent.addView(card, params);
        LinearLayout body = column(parent.getContext());
        card.addView(body);
        return body;
    }

    public static TextInputEditText field(LinearLayout parent, String label, String value, int type, int id) {
        TextInputLayout wrapper = new TextInputLayout(parent.getContext());
        wrapper.setHint(label);
        wrapper.setBoxBackgroundMode(TextInputLayout.BOX_BACKGROUND_OUTLINE);
        TextInputEditText field = new TextInputEditText(parent.getContext());
        field.setId(id);
        field.setInputType(type);
        field.setSingleLine(true);
        field.setText(value);
        wrapper.addView(field, new LinearLayout.LayoutParams(-1, -2));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(0, dp(parent.getContext(), 8), 0, dp(parent.getContext(), 8));
        parent.addView(wrapper, params);
        return field;
    }

    public static void nameDialog(Context context, String title, String initial, TextAction action) {
        LinearLayout body = column(context);
        TextInputEditText input = field(body, "Име", initial, InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES, bg.liftlog.R.id.name_input);
        androidx.appcompat.app.AlertDialog dialog = new MaterialAlertDialogBuilder(context)
                .setTitle(title).setView(body).setNegativeButton("Отказ", null)
                .setPositiveButton("Запази", null).create();
        dialog.setOnShowListener(ignored -> dialog.getButton(-1).setOnClickListener(view -> {
            try {
                action.accept(TrainingRules.name(input.getText().toString()));
                dialog.dismiss();
            } catch (IllegalArgumentException error) { input.setError(error.getMessage()); }
        }));
        dialog.show();
    }

    public static void confirm(Context context, String message, Runnable action) {
        new MaterialAlertDialogBuilder(context).setTitle("Изтриване?").setMessage(message)
                .setNegativeButton("Отказ", null).setPositiveButton("Изтрий", (dialog, which) -> action.run()).show();
    }

    public static String date(long time) {
        return new SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.getDefault()).format(new Date(time));
    }

    public static void empty(LinearLayout parent, String title, String subtitle) {
        LinearLayout card = card(parent);
        text(card, title, 22, true);
        text(card, subtitle, 16, false);
    }
}
