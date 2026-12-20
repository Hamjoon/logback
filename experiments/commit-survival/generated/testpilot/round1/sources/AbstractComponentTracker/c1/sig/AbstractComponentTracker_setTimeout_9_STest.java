package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link AbstractComponentTracker#setTimeout(long)}.
 */
public class AbstractComponentTracker_setTimeout_9_STest {

    @Test
    public void testSetTimeout() throws Exception {
        // Create a real‑method mock of the abstract class so that we can invoke the concrete
        // implementation of setTimeout while the abstract methods remain stubbed.
        AbstractComponentTracker tracker = Mockito.mock(AbstractComponentTracker.class, Mockito.CALLS_REAL_METHODS);

        // Choose a non‑default timeout value.
        long expectedTimeout = 5_000L;

        // Invoke the method under test.
        tracker.setTimeout(expectedTimeout);

        // Verify that the internal 'timeout' field was updated.
        Field timeoutField = AbstractComponentTracker.class.getDeclaredField("timeout");
        timeoutField.setAccessible(true);
        long actualTimeout = (Long) timeoutField.get(tracker);

        assertEquals("The timeout field should be updated to the value passed to setTimeout",
                expectedTimeout, actualTimeout);
    }
}
