package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link AbstractComponentTracker#setTimeout(long)}.
 */
public class AbstractComponentTracker_setTimeout_9_SBTest {

    /**
     * Verifies that {@code setTimeout} correctly updates the internal {@code timeout}
     * field of an {@link AbstractComponentTracker} instance.
     */
    @Test
    public void testSetTimeout() throws Exception {
        // Create a minimal concrete instance of the abstract class.
        AbstractComponentTracker<Object> tracker = new AbstractComponentTracker<Object>() {
            // No abstract methods to implement in the current Logback version;
            // the anonymous subclass is sufficient for instantiation.
        };

        // Ensure the default timeout is the one defined by CoreConstants.
        Field timeoutField = AbstractComponentTracker.class.getDeclaredField("timeout");
        timeoutField.setAccessible(true);
        long defaultTimeout = timeoutField.getLong(tracker);
        assertEquals(CoreConstants.DEFAULT_COMPONENT_TRACKER_TIMEOUT, defaultTimeout);

        // Change the timeout and verify the change via reflection.
        long newTimeout = 7_500L;
        tracker.setTimeout(newTimeout);
        long actualTimeout = timeoutField.getLong(tracker);
        assertEquals(newTimeout, actualTimeout);
    }
}
