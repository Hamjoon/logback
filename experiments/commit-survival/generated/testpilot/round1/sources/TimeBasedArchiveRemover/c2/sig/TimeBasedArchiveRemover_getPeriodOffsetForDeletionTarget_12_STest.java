package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_getPeriodOffsetForDeletionTarget_12_STest {

    /**
     * Simple concrete subclass that exposes the protected method for testing.
     */
    private static class TestRemover extends TimeBasedArchiveRemover {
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
        assertEquals("Unbounded history should yield offset 0", 0,
                remover.callGetPeriodOffsetForDeletionTarget());

        // 2. cleanHistoryOnStart = true with a finite maxHistory
        remover.setMaxHistory(5);
        remover.setCleanHistoryOnStart(true);
        assertEquals("When cleanHistoryOnStart is true, offset should equal maxHistory", 5,
                remover.callGetPeriodOffsetForDeletionTarget());

        // 3. cleanHistoryOnStart = false with the same maxHistory
        remover.setCleanHistoryOnStart(false);
        assertEquals("When cleanHistoryOnStart is false, offset should be maxHistory - 1", 4,
                remover.callGetPeriodOffsetForDeletionTarget());
    }
}
