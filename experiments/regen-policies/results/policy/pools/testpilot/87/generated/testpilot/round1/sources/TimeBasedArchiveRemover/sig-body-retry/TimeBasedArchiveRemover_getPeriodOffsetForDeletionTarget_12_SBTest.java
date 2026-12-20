package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link TimeBasedArchiveRemover#getPeriodOffsetForDeletionTarget()}.
 */
public class TimeBasedArchiveRemover_getPeriodOffsetForDeletionTarget_12_SBTest {

    /**
     * Subclass that exposes the protected {@code getPeriodOffsetForDeletionTarget}
     * method as public for testing. It supplies a no‑arg constructor that forwards
     * {@code null} arguments to the superclass constructor (the implementation
     * tolerates {@code null} for these parameters in the context of this test).
     */
    private static class TestRemover extends TimeBasedArchiveRemover {
        public TestRemover() {
            super(null, null); // FileNamePattern and RollingCalendar are not needed for this test
        }

        public int exposeGetPeriodOffsetForDeletionTarget() {
            return super.getPeriodOffsetForDeletionTarget();
        }
    }

    @Test
    public void testGetPeriodOffsetForDeletionTarget() throws Exception {
        TestRemover remover = new TestRemover();

        // Use reflection to set the protected field 'maxHistory' (if a public setter is not available)
        Field maxHistoryField = TimeBasedArchiveRemover.class.getDeclaredField("maxHistory");
        maxHistoryField.setAccessible(true);

        // Scenario 1: maxHistory = 5 -> expected offset = -5 - 1 = -6
        maxHistoryField.setInt(remover, 5);
        assertEquals("Offset should be -maxHistory-1 when maxHistory=5", -6,
                remover.exposeGetPeriodOffsetForDeletionTarget());

        // Scenario 2: maxHistory = 0 -> expected offset = -0 - 1 = -1
        maxHistoryField.setInt(remover, 0);
        assertEquals("Offset should be -maxHistory-1 when maxHistory=0", -1,
                remover.exposeGetPeriodOffsetForDeletionTarget());

        // Scenario 3: maxHistory = -3 (negative history is unusual but should follow the formula)
        maxHistoryField.setInt(remover, -3);
        assertEquals("Offset should be -maxHistory-1 when maxHistory=-3", 2,
                remover.exposeGetPeriodOffsetForDeletionTarget());
    }
}
