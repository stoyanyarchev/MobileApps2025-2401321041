package bg.liftlog.domain;

import java.util.Locale;

/** Pure Java validation shared by the repository and the user interface. */
public final class TrainingRules {
    private TrainingRules() { }

    public static String name(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("Въведи име.");
        }
        String result = raw.trim().replaceAll("\\s+", " ");
        if (result.isEmpty() || result.length() > 60) {
            throw new IllegalArgumentException("Името трябва да е от 1 до 60 символа.");
        }
        return result;
    }

    public static String key(String name) {
        return name(name).toLowerCase(Locale.ROOT);
    }

    public static double weight(String raw) {
        try {
            double value = Double.parseDouble(raw.trim().replace(',', '.'));
            if (!Double.isFinite(value) || value < 0 || value > 1000) {
                throw new NumberFormatException();
            }
            return value;
        } catch (RuntimeException error) {
            throw new IllegalArgumentException("Тежест: от 0 до 1000 кг (0 за собствено тегло).");
        }
    }

    public static int reps(String raw) {
        try {
            int value = Integer.parseInt(raw.trim());
            if (value < 1 || value > 999) {
                throw new NumberFormatException();
            }
            return value;
        } catch (RuntimeException error) {
            throw new IllegalArgumentException("Повторения: цяло число от 1 до 999.");
        }
    }

    public static String number(double value) {
        return String.format(Locale.getDefault(), "%.1f", value).replaceAll("[.,]0$", "");
    }

    public static long remainingSeconds(long deadline, long now) {
        return Math.max(0L, (deadline - now + 999L) / 1000L);
    }
}
