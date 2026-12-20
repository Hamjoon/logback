package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.io.PrintStream;

/**
 * Tests for {@link OnPrintStreamStatusListenerBase#setRetrospective(long)}.
 */
public class OnPrintStreamStatusListenerBase_setRetrospective_5_SBTest {

    /**
     * Verifies that {@code setRetrospective} correctly updates the internal
     * {@code retrospectiveThresold} field.
     */
    @Test
    public void testSetRetrospective() throws Exception {
        // Create a minimal concrete instance of the abstract base class.
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase() {
            // Implement the abstract method required by the base class.
            @Override
            public PrintStream getPrintStream() {
                // For testing purposes any PrintStream works; System.out is fine.
                return System.out;
            }

            // Implement LifeCycle methods (they are abstract in the hierarchy).
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return false; }
        };

        // Use reflection to obtain the private field that stores the threshold.
        Field retrospectiveField = OnPrintStreamStatusListenerBase.class
                .getDeclaredField("retrospectiveThresold");
        retrospectiveField.setAccessible(true);

        // Ensure the default value is the expected initial state (usually 0L).
        long defaultValue = retrospectiveField.getLong(listener);
        assertEquals("Default retrospective threshold should be 0", 0L, defaultValue);

        // Set a new retrospective value and verify the field is updated.
        long newThreshold = 123456789L;
        listener.setRetrospective(newThreshold);
        long updatedValue = retrospectiveField.getLong(listener);
        assertEquals("Retrospective threshold should be updated by setRetrospective",
                newThreshold, updatedValue);

        // Also verify that setting a different value works.
        long anotherThreshold = 42L;
        listener.setRetrospective(anotherThreshold);
        long anotherUpdated = retrospectiveField.getLong(listener);
        assertEquals("Retrospective threshold should reflect the latest set value",
                anotherThreshold, anotherUpdated);
    }
}
