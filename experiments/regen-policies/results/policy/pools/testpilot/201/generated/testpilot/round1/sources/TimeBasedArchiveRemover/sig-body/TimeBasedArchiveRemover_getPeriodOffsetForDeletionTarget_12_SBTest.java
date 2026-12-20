package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_getPeriodOffsetForDeletionTarget_12_SBTest {

    /**
     * Subclass that exposes the protected {@code getPeriodOffsetForDeletionTarget()}
     * method and allows us to set {@code maxHistory} directly.
     */
    private static class TestRemover extends TimeBasedArchiveRemover {
        TestRemover(int maxHistory) {
            // The field {@code maxHistory} is protected in the superclass,
            // so we can assign it directly.
            this.maxHistory = maxHistory;
        }

        int invokeGetPeriodOffsetForDeletionTarget() {
            return super.getPeriodOffsetForDeletionTarget();
        }
    }

    @Test
    public void testGetPeriodOffsetForDeletionTarget() {
        // maxHistory = 0  => expected offset = -1
        TestRemover removerZero = new TestRemover(0);
        assertEquals("Offset should be -1 when maxHistory is 0",
                -1, removerZero.invokeGetPeriodOffsetForDeletionTarget());

        // maxHistory = 5  => expected offset = -6
        TestRemover removerFive = new TestRemover(5);
        assertEquals("Offset should be -(maxHistory+1) when maxHistory is 5",
                -6, removerFive.invokeGetPeriodOffsetForDeletionTarget());

        // maxHistory = 10 => expected offset = -11
        TestRemover removerTen = new TestRemover(10);
        assertEquals("Offset should be -(maxHistory+1) when maxHistory is 10",
                -11, removerTen.invokeGetPeriodOffsetForDeletionTarget());

        // Edge case: negative maxHistory (not typical usage, but method is pure arithmetic)
        TestRemover removerNeg = new TestRemover(-3);
        assertEquals("Offset should be -(maxHistory+1) even for negative maxHistory",
                2, removerNeg.invokeGetPeriodOffsetForDeletionTarget());
    }
}
