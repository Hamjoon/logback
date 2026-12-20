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
            @Override
            protected boolean isComponentStale(Object component) {
                // The staleness logic is irrelevant for this test.
                return false;
            }
        };

        // Access the private timeout field via reflection.
        Field timeoutField = AbstractComponentTracker.class.getDeclaredField("timeout");
        timeoutField.setAccessible(true);
        long defaultTimeout = timeoutField.getLong(tracker);

        // The default timeout should be a positive value (the exact value is defined
        // by Logback's CoreConstants, but we avoid a direct reference to keep the test
        // compatible with different Logback versions).
        assertTrue("Default timeout should be positive", defaultTimeout > 0);

        // Change the timeout and verify the change via reflection.
        long newTimeout = 7_500L;
        tracker.setTimeout(newTimeout);
        long actualTimeout = timeoutField.getLong(tracker);
        assertEquals(newTimeout, actualTimeout);
    }
}
