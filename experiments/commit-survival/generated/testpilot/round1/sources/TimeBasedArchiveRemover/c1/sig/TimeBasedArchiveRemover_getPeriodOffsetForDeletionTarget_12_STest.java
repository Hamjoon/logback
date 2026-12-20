package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_getPeriodOffsetForDeletionTarget_12_STest {

    /**
     * Subclass that exposes the protected {@code getPeriodOffsetForDeletionTarget()}
     * method and allows the test to inject a custom {@code fileNamePattern}.
     */
    private static class TestableTimeBasedArchiveRemover extends TimeBasedArchiveRemover {
        // expose the protected method
        int exposeGetPeriodOffsetForDeletionTarget() {
            return super.getPeriodOffsetForDeletionTarget();
        }
    }

    /**
     * Helper that injects a {@code fileNamePattern} value into the remover instance
     * via reflection (the field is not public).
     */
    private static void setFileNamePattern(TimeBasedArchiveRemover remover, String pattern) throws Exception {
        java.lang.reflect.Field f = TimeBasedArchiveRemover.class.getDeclaredField("fileNamePattern");
        f.setAccessible(true);
        f.set(remover, pattern);
    }

    @Test
    public void testGetPeriodOffsetForDeletionTarget() throws Exception {
        // Create the testable remover and give it a dummy context (required by the base class)
        TestableTimeBasedArchiveRemover remover = new TestableTimeBasedArchiveRemover();
        remover.setContext(new ContextAwareBase());

        // Case 1: pattern contains an index token (%i) after the date token – offset should be 1
        setFileNamePattern(remover, "log-%d{yyyy-MM-dd}.%i.gz");
        int offsetWithIndex = remover.exposeGetPeriodOffsetForDeletionTarget();
        assertEquals("Offset should be 1 when pattern contains %i after the date token", 1, offsetWithIndex);

        // Case 2: pattern does NOT contain an index token – offset should be 0
        setFileNamePattern(remover, "log-%d{yyyy-MM-dd}.log");
        int offsetWithoutIndex = remover.exposeGetPeriodOffsetForDeletionTarget();
        assertEquals("Offset should be 0 when pattern does not contain %i", 0, offsetWithoutIndex);
    }
}
