package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_getPeriodOffsetForDeletionTarget_12_SBTest {

    /**
     * Subclass that exposes the protected {@code getPeriodOffsetForDeletionTarget()}
     * method and allows us to set {@code maxHistory} directly.
     */
    private static class TestRemover extends TimeBasedArchiveRemover {
        TestRemover(int maxHistory) {
            // {@code maxHistory} is a protected field in the superclass.
            this.maxHistory = maxHistory;
        }

        int invokeGetPeriodOffsetForDeletionTarget() {
            return getPeriodOffsetForDeletionTarget();
        }
    }

    @Test
    public void testGetPeriodOffsetForDeletionTarget() {
        // Test a variety of maxHistory values, including the edge case 0.
        int[] maxHistories = {0, 1, 5, 10};

        for (int maxHistory : maxHistories) {
            TestRemover remover = new TestRemover(maxHistory);
            int expected = -maxHistory - 1;
            int actual = remover.invokeGetPeriodOffsetForDeletionTarget();

            assertEquals(
                "Period offset should be -maxHistory-1 for maxHistory = " + maxHistory,
                expected,
                actual
            );
        }
    }
}
