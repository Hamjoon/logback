package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractComponentTracker#getTimeout()}.
 */
public class AbstractComponentTracker_getTimeout_8_STest {

    @Test
    public void testGetTimeout() {
        // Create a real‑method mock of the abstract class so that we can invoke its concrete logic.
        AbstractComponentTracker tracker = Mockito.mock(AbstractComponentTracker.class, Mockito.CALLS_REAL_METHODS);

        // 1. Verify the default timeout matches the constant defined in CoreConstants.
        long expectedDefault = CoreConstants.DEFAULT_COMPONENT_TRACKER_TIMEOUT_MS;
        assertEquals("The default timeout should be the value defined in CoreConstants",
                expectedDefault, tracker.getTimeout());

        // 2. Change the timeout via the public setter and verify the getter reflects the new value.
        long newTimeout = 12_345L;
        tracker.setTimeout(newTimeout);
        assertEquals("After setting a new timeout, getTimeout() should return the updated value",
                newTimeout, tracker.getTimeout());
    }
}
