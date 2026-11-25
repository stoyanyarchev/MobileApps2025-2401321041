package bg.liftlog.domain;

import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class TrainingRulesTest {
    @Test public void namesTrimAndCollapseWhitespace() {
        assertEquals("Горна част", TrainingRules.name("  Горна  \n част  "));
        assertEquals("лежанка", TrainingRules.key(" ЛЕЖАНКА "));
        assertEquals("a".repeat(60), TrainingRules.name("a".repeat(60)));
    }

    @Test public void invalidNamesAreRejected() {
        for (String value : new String[]{null, "", "   ", "a".repeat(61)}) {
            assertThrows(IllegalArgumentException.class, () -> TrainingRules.name(value));
        }
    }

    @Test public void weightsAcceptBothDecimalSeparatorsAndBoundaries() {
        assertEquals(42.5, TrainingRules.weight("42,5"), 0.001);
        assertEquals(42.5, TrainingRules.weight(" 42.5 "), 0.001);
        assertEquals(0, TrainingRules.weight("0"), 0.001);
        assertEquals(1000, TrainingRules.weight("1000"), 0.001);
    }

    @Test public void invalidWeightsAreRejected() {
        for (String value : new String[]{null, "", "abc", "-1", "1000.1", "NaN", "Infinity", "1,2,3"}) {
            assertThrows(IllegalArgumentException.class, () -> TrainingRules.weight(value));
        }
    }

    @Test public void repetitionsAcceptBoundaries() {
        assertEquals(1, TrainingRules.reps("1"));
        assertEquals(999, TrainingRules.reps("999"));
        assertEquals(10, TrainingRules.reps(" 10 "));
    }

    @Test public void invalidRepetitionsAreRejected() {
        for (String value : new String[]{null, "", "0", "-1", "1.5", "1000", "NaN", "999999999999"}) {
            assertThrows(IllegalArgumentException.class, () -> TrainingRules.reps(value));
        }
    }

    @Test public void formatOmitsRedundantDecimal() {
        assertEquals("40", TrainingRules.number(40));
        assertEquals("0", TrainingRules.number(0));
        assertEquals(42.5, TrainingRules.weight(TrainingRules.number(42.5)), 0.001);
    }

    @Test public void timerRoundsUpAndNeverBecomesNegative() {
        assertEquals(90, TrainingRules.remainingSeconds(91000, 1000));
        assertEquals(1, TrainingRules.remainingSeconds(1001, 1000));
        assertEquals(0, TrainingRules.remainingSeconds(1000, 1000));
        assertEquals(0, TrainingRules.remainingSeconds(1000, 100000));
    }
}
