package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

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
            // The abstract class does not declare any abstract methods, but we
            // provide empty implementations for LifeCycle just in case.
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
