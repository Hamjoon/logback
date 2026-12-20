package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link AbstractComponentTracker#setTimeout(long)}.
 * The test creates a real (partial) instance of the abstract class using
 * Mockito's CALLS_REAL_METHODS mode, invokes {@code setTimeout} and then
 * verifies that the private {@code timeout} field has been updated accordingly.
 */
public class AbstractComponentTracker_setTimeout_9_SBTest {

    @Test
    public void testSetTimeout() throws Exception {
        // Create a concrete instance of the abstract class with real method calls.
        AbstractComponentTracker tracker = Mockito.mock(
                AbstractComponentTracker.class,
                Mockito.CALLS_REAL_METHODS);

        // Helper to read the private 'timeout' field via reflection.
        Field timeoutField = AbstractComponentTracker.class.getDeclaredField("timeout");
        timeoutField.setAccessible(true);

        // 1. Set a positive timeout and verify.
        long positiveTimeout = 12_345L;
        tracker.setTimeout(positiveTimeout);
        assertEquals("Timeout should be set to the positive value supplied",
                positiveTimeout, timeoutField.getLong(tracker));

        // 2. Set zero timeout and verify.
        long zeroTimeout = 0L;
        tracker.setTimeout(zeroTimeout);
        assertEquals("Timeout should be set to zero",
                zeroTimeout, timeoutField.getLong(tracker));

        // 3. Set a negative timeout (allowed by the setter) and verify.
        long negativeTimeout = -1L;
        tracker.setTimeout(negativeTimeout);
        assertEquals("Timeout should be set to the negative value supplied",
                negativeTimeout, timeoutField.getLong(tracker));
    }
}
