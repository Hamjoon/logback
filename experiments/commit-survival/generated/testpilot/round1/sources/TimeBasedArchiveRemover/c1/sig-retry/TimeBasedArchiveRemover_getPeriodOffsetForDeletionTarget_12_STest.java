package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link TimeBasedArchiveRemover#getPeriodOffsetForDeletionTarget()}.
 *
 * The original test failed because:
 * <ul>
 *   <li>It imported {@code ContextAwareBase} from the wrong package.</li>
 *   <li>{@code TimeBasedArchiveRemover} does not have a no‑arg constructor – it requires a {@code FileNamePattern}
 *       and a {@code RollingCalendar}.</li>
 *   <li>The test tried to instantiate {@code ContextAwareBase} directly, which is abstract.</li>
 * </ul>
 *
 * This fixed version supplies the required constructor arguments, uses the correct import for
 * {@code ContextAwareBase}, and creates a real {@code ContextBase} instance for the test.
 */
public class TimeBasedArchiveRemover_getPeriodOffsetForDeletionTarget_12_STest {

    /**
     * Subclass that exposes the protected {@code getPeriodOffsetForDeletionTarget()}
     * method and forwards the required constructor arguments to the superclass.
     */
    private static class TestableTimeBasedArchiveRemover extends TimeBasedArchiveRemover {
        TestableTimeBasedArchiveRemover(FileNamePattern fileNamePattern, RollingCalendar rollingCalendar) {
            super(fileNamePattern, rollingCalendar);
        }

        /** Exposes the protected method for testing. */
        int exposeGetPeriodOffsetForDeletionTarget() {
            return super.getPeriodOffsetForDeletionTarget();
        }
    }

    /**
     * Helper that injects a {@code fileNamePattern} value into the remover instance
     * via reflection (the field is not public).
     */
    private static void setFileNamePattern(TimeBasedArchiveRemover remover, String pattern) throws Exception {
        Field f = TimeBasedArchiveRemover.class.getDeclaredField("fileNamePattern");
        f.setAccessible(true);
        f.set(remover, pattern);
    }

    @Test
    public void testGetPeriodOffsetForDeletionTarget() throws Exception {
        // Create a minimal Context required by the helper classes
        Context context = new ContextBase();

        // Dummy pattern and calendar – they will be overwritten by reflection in the test cases
        FileNamePattern dummyPattern = new FileNamePattern("log-%d{yyyy-MM-dd}.log", context);
        RollingCalendar dummyCalendar = new RollingCalendar(context, dummyPattern.getDatePattern());

        // Instantiate the testable remover and set its context
        TestableTimeBasedArchiveRemover remover = new TestableTimeBasedArchiveRemover(dummyPattern, dummyCalendar);
        remover.setContext(context);

        // --------------------------------------------------------------
        // Case 1: pattern contains an index token (%i) after the date token – offset should be 1
        // --------------------------------------------------------------
        setFileNamePattern(remover, "log-%d{yyyy-MM-dd}.%i.gz");
        int offsetWithIndex = remover.exposeGetPeriodOffsetForDeletionTarget();
        assertEquals("Offset should be 1 when pattern contains %i after the date token", 1, offsetWithIndex);

        // --------------------------------------------------------------
        // Case 2: pattern does NOT contain an index token – offset should be 0
        // --------------------------------------------------------------
        setFileNamePattern(remover, "log-%d{yyyy-MM-dd}.log");
        int offsetWithoutIndex = remover.exposeGetPeriodOffsetForDeletionTarget();
        assertEquals("Offset should be 0 when pattern does not contain %i", 0, offsetWithoutIndex);
    }
}
