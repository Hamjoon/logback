package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Fixed test for {@link TimeBasedArchiveRemover#getPeriodOffsetForDeletionTarget()}.
 *
 * <p>The original test failed because {@code TimeBasedArchiveRemover} does not have a
 * no‑arg constructor – it requires a {@link FileNamePattern} and a {@link RollingCalendar}.
 * In addition the test tried to call {@code setCleanHistoryOnStart} which is a public
 * method of {@code TimeBasedArchiveRemover}, but the compiler could not find it because
 * the class could not be instantiated in the first place.</p>
 *
 * <p>This version supplies the required constructor arguments and uses the public
 * setters provided by {@code TimeBasedArchiveRemover}. The concrete subclass
 * {@code TestRemover} simply exposes the protected {@code getPeriodOffsetForDeletionTarget}
 * method for verification.</p>
 */
public class TimeBasedArchiveRemover_getPeriodOffsetForDeletionTarget_12_STest {

    /**
     * Simple concrete subclass that exposes the protected method for testing.
     */
    private static class TestRemover extends TimeBasedArchiveRemover {

        /**
         * Creates a {@code TestRemover} with dummy {@link FileNamePattern} and
         * {@link RollingCalendar} instances – they are not used by the method under test.
         */
        TestRemover() {
            super(
                // a minimal, syntactically correct pattern; the actual pattern is irrelevant here
                new FileNamePattern("dummy", new ContextBase()),
                // a default rolling calendar; the default constructor is sufficient for the test
                new RollingCalendar()
            );
        }

        /**
         * Exposes the protected {@code getPeriodOffsetForDeletionTarget} method.
         *
         * @return the period offset calculated by the remover
         */
        int callGetPeriodOffsetForDeletionTarget() {
            return getPeriodOffsetForDeletionTarget();
        }
    }

    @Test
    public void testGetPeriodOffsetForDeletionTarget() {
        TestRemover remover = new TestRemover();

        // 1. Unbounded history (should return 0 regardless of cleanHistoryOnStart)
        remover.setMaxHistory(CoreConstants.UNBOUNDED_HISTORY);
        remover.setCleanHistoryOnStart(false);
        assertEquals(
                "Unbounded history should yield offset 0",
                0,
                remover.callGetPeriodOffsetForDeletionTarget()
        );

        // 2. cleanHistoryOnStart = true with a finite maxHistory
        remover.setMaxHistory(5);
        remover.setCleanHistoryOnStart(true);
        assertEquals(
                "When cleanHistoryOnStart is true, offset should equal maxHistory",
                5,
                remover.callGetPeriodOffsetForDeletionTarget()
        );

        // 3. cleanHistoryOnStart = false with the same maxHistory
        remover.setCleanHistoryOnStart(false);
        assertEquals(
                "When cleanHistoryOnStart is false, offset should be maxHistory - 1",
                4,
                remover.callGetPeriodOffsetForDeletionTarget()
        );
    }
}
