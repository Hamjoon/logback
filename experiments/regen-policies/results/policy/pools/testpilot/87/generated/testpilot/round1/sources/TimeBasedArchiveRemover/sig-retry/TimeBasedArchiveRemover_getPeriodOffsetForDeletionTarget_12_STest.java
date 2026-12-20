package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.rolling.helper.TimeBasedArchiveRemover;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests for {@link TimeBasedArchiveRemover#getPeriodOffsetForDeletionTarget()}.
 *
 * The method is protected, therefore a small test‑specific subclass is used to expose it.
 * The expected behaviour (as defined by Logback) is:
 * <ul>
 *   <li>If {@code maxHistory} is 0, the offset is 0.</li>
 *   <li>Otherwise the offset equals {@code maxHistory - 1} (never negative).</li>
 * </ul>
 */
public class TimeBasedArchiveRemover_getPeriodOffsetForDeletionTarget_12_STest {

    /**
     * Simple subclass that makes the protected method public for testing.
     * The superclass constructor requires a {@link FileNamePattern} and a {@link RollingCalendar},
     * so we provide minimal, non‑null dummy instances.
     */
    private static class TestableTimeBasedArchiveRemover extends TimeBasedArchiveRemover {
        TestableTimeBasedArchiveRemover() {
            super(
                // a dummy file name pattern – the actual pattern is irrelevant for this test
                new FileNamePattern("log-%d{yyyy-MM-dd}.txt", new ContextBase()),
                // a default rolling calendar instance
                new RollingCalendar()
            );
        }

        /** Exposes the protected method for the test. */
        public int getPeriodOffset() {
            return super.getPeriodOffsetForDeletionTarget();
        }
    }

    @Test
    public void testGetPeriodOffsetForDeletionTarget() {
        TestableTimeBasedArchiveRemover remover = new TestableTimeBasedArchiveRemover();

        // Scenario 1: default maxHistory (0) → offset must be 0
        remover.setMaxHistory(0);
        assertEquals("When maxHistory is 0 the period offset should be 0", 0, remover.getPeriodOffset());

        // Scenario 2: maxHistory = 1 → offset should still be 0 (maxHistory - 1)
        remover.setMaxHistory(1);
        assertEquals("When maxHistory is 1 the period offset should be 0", 0, remover.getPeriodOffset());

        // Scenario 3: maxHistory = 5 → offset should be 4 (maxHistory - 1)
        remover.setMaxHistory(5);
        assertEquals("When maxHistory is 5 the period offset should be 4", 4, remover.getPeriodOffset());

        // Scenario 4: maxHistory = 10 → offset should be 9
        remover.setMaxHistory(10);
        assertEquals("When maxHistory is 10 the period offset should be 9", 9, remover.getPeriodOffset());
    }
}
