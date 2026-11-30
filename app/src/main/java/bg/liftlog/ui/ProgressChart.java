package bg.liftlog.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;
import bg.liftlog.domain.TrainingRules;
import bg.liftlog.domain.TrainingStats;
import com.google.android.material.color.MaterialColors;
import java.util.List;

/** Time-based chart; the textual list below is the accessible equivalent. */
public final class ProgressChart extends View {
    private final List<TrainingStats.Point> points;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();

    public ProgressChart(Context context) { this(context, java.util.Collections.emptyList()); }

    public ProgressChart(Context context, List<TrainingStats.Point> points) {
        super(context);
        this.points = points;
        setContentDescription("Графика на тежестта. Стойностите по дати са изписани под нея.");
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (points.isEmpty()) { return; }
        float left = Ui.dp(getContext(), 52);
        float right = getWidth() - Ui.dp(getContext(), 20);
        float top = Ui.dp(getContext(), 24);
        float bottom = getHeight() - Ui.dp(getContext(), 36);
        double max = Math.max(10, points.stream().mapToDouble(point -> point.weight).max().orElse(10) * 1.15);
        paint.setTextSize(Ui.dp(getContext(), 12));
        paint.setStrokeWidth(Ui.dp(getContext(), 1));
        for (int i = 0; i <= 4; i++) {
            float y = bottom - (bottom - top) * i / 4;
            paint.setColor(MaterialColors.getColor(this, com.google.android.material.R.attr.colorOutlineVariant));
            canvas.drawLine(left, y, right, y, paint);
            paint.setColor(MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnSurfaceVariant));
            canvas.drawText(TrainingRules.number(max * i / 4), 0, y, paint);
        }
        path.reset();
        long first = points.get(0).time;
        long span = points.get(points.size() - 1).time - first;
        paint.setColor(MaterialColors.getColor(this, androidx.appcompat.R.attr.colorPrimary));
        for (int i = 0; i < points.size(); i++) {
            TrainingStats.Point point = points.get(i);
            float x = span == 0 ? (left + right) / 2 : left + (right - left) * (point.time - first) / span;
            float y = bottom - (float) (point.weight / max) * (bottom - top);
            if (i == 0) { path.moveTo(x, y); } else { path.lineTo(x, y); }
            canvas.drawCircle(x, y, Ui.dp(getContext(), 4), paint);
        }
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Ui.dp(getContext(), 3));
        canvas.drawPath(path, paint);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawText("кг / време →", left, getHeight() - Ui.dp(getContext(), 8), paint);
    }
}
