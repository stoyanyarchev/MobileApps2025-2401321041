package bg.liftlog;

import android.content.Context;
import android.app.Activity;
import android.content.pm.ActivityInfo;
import android.graphics.Bitmap;
import java.io.File;
import java.io.FileOutputStream;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry;
import androidx.test.runner.lifecycle.Stage;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import bg.liftlog.ui.MainActivity;
import org.junit.Test;
import org.junit.runner.RunWith;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

@RunWith(AndroidJUnit4.class)
public class TrainingFlowTest {
    private final List<WeakReference<Activity>> retired = new ArrayList<>();

    private void rotate(int orientation) {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            for (Activity activity : ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(Stage.RESUMED)) {
                retired.add(new WeakReference<>(activity));
                activity.setRequestedOrientation(orientation);
            }
        });
        InstrumentationRegistry.getInstrumentation().waitForIdleSync();
    }

    private void assertActivitiesReleased() {
        for (int attempt = 0; attempt < 20; attempt++) {
            Runtime.getRuntime().gc();
            System.runFinalization();
            if (retired.stream().allMatch(reference -> reference.get() == null)) { return; }
            android.os.SystemClock.sleep(250);
        }
        org.junit.Assert.assertTrue("Rotated Activity should be collectible",
                retired.stream().allMatch(reference -> reference.get() == null));
    }
    private void screenshot(String name) {
        InstrumentationRegistry.getInstrumentation().waitForIdleSync();
        Bitmap bitmap = InstrumentationRegistry.getInstrumentation().getUiAutomation().takeScreenshot();
        File folder = InstrumentationRegistry.getInstrumentation().getTargetContext().getExternalFilesDir("screenshots");
        try (FileOutputStream output = new FileOutputStream(new File(folder, name + ".png"))) {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, output);
        } catch (java.io.IOException error) { throw new AssertionError(error); }
        finally { if (bitmap != null) { bitmap.recycle(); } }
        shell("mkdir -p /sdcard/Download/liftlog-shots");
        shell("cp " + new File(folder, name + ".png").getAbsolutePath() + " /sdcard/Download/liftlog-shots/");
    }

    private void shell(String command) {
        try (android.os.ParcelFileDescriptor descriptor = InstrumentationRegistry.getInstrumentation()
                .getUiAutomation().executeShellCommand(command);
                java.io.InputStream stream = new android.os.ParcelFileDescriptor.AutoCloseInputStream(descriptor)) {
            while (stream.read() != -1) { /* Wait until the screenshot has been copied. */ }
        } catch (java.io.IOException error) { throw new AssertionError(error); }
    }
    private void awaitText(String text) {
        long end = android.os.SystemClock.uptimeMillis() + 10000;
        Throwable last = null;
        while (android.os.SystemClock.uptimeMillis() < end) {
            try { onView(withText(text)).check(matches(withText(text))); return; }
            catch (AssertionError | RuntimeException error) { last = error; }
            android.os.SystemClock.sleep(100);
        }
        throw new AssertionError("UI did not show: " + text, last);
    }

    @Test public void createEditTrainFinishAndReadPersistedHistory() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        context.deleteDatabase("liftlog.db");
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            onView(withText("+ Нов план")).perform(click());
            onView(withId(R.id.name_input)).perform(replaceText("Моята тренировка"), closeSoftKeyboard());
            onView(withText("Запази")).perform(click());
            awaitText("Моята тренировка");
            onView(withText("Отвори плана")).perform(scrollTo(), click());
            onView(withText("Преименувай план")).perform(scrollTo(), click());
            onView(withId(R.id.name_input)).perform(replaceText("Горна част"), closeSoftKeyboard());
            onView(withText("Запази")).perform(click());
            onView(withText("+ Добави упражнение")).perform(scrollTo(), click());
            onView(withId(R.id.name_input)).perform(replaceText("Лежанка"), closeSoftKeyboard());
            onView(withText("Запази")).perform(click());
            awaitText("01  /  Лежанка");
            onView(withText("Започни тренировка")).perform(scrollTo(), click());
            awaitText("В ПРОЦЕС • ЗАПАЗВА СЕ АВТОМАТИЧНО");
            onView(withText("+ Запиши серия · Лежанка")).perform(scrollTo(), click());
            onView(withId(R.id.weight_input)).perform(replaceText("40"));
            onView(withId(R.id.reps_input)).perform(replaceText("10"), closeSoftKeyboard());
            onView(withText("Запази серия")).perform(click());
            awaitText("Серия 1    40 кг × 10");
            onView(withText("Почивка 90 сек")).perform(scrollTo(), click());
            rotate(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
            awaitText("Серия 1    40 кг × 10");
            rotate(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
            awaitText("Серия 1    40 кг × 10");
            onView(withText("В ПРОЦЕС • ЗАПАЗВА СЕ АВТОМАТИЧНО")).perform(scrollTo());
            screenshot("02-workout");
            onView(withText("Редактирай серия 1")).perform(scrollTo(), click());
            onView(withId(R.id.weight_input)).perform(replaceText("42.5"), closeSoftKeyboard());
            onView(withText("Запази серия")).perform(click());
            onView(withText("Завърши тренировката")).perform(scrollTo(), click());
            onView(withText("Завърши")).perform(click());
            awaitText("Сподели тренировката");
            onView(withText("Сподели тренировката")).perform(scrollTo()).check(matches(isDisplayed()));
            pressBack();
            onView(withId(R.id.nav_history)).perform(click());
            awaitText("Горна част");
            screenshot("03-history");
            scenario.recreate();
            awaitText("Горна част");
            onView(withId(R.id.nav_progress)).perform(click());
            awaitText("ЛИЧЕН РЕКОРД • НАЙ-ГОЛЯМА ТЕЖЕСТ");
            screenshot("04-progress");
            onView(withText("Тема")).perform(click());
            onView(withText("Тъмна")).perform(click());
            awaitText("ЛИЧЕН РЕКОРД • НАЙ-ГОЛЯМА ТЕЖЕСТ");
            screenshot("05-dark");
            onView(withId(R.id.nav_plans)).perform(click());
            screenshot("01-plans");
            onView(withText("Отвори плана")).perform(scrollTo(), click());
            onView(withText("Премахни упражнение")).perform(scrollTo(), click());
            onView(withText("Изтрий")).perform(click());
            awaitText("Какво тренираш днес?");
            onView(withText("Изтрий план")).perform(scrollTo(), click());
            onView(withText("Изтрий")).perform(click());
            awaitText("Започни със своя план");
            onView(withId(R.id.nav_history)).perform(click());
            awaitText("Горна част");
            onView(withText("Виж тренировката")).perform(scrollTo(), click());
            onView(withText("Изтрий серия 1")).perform(scrollTo(), click());
            onView(withText("Изтрий")).perform(click());
            awaitText("0 серии  /  0 кг");
            onView(withText("Изтрий тренировката")).perform(scrollTo(), click());
            onView(withText("Изтрий")).perform(click());
            awaitText("Първата е пред теб");
        }
        assertActivitiesReleased();
    }
}
