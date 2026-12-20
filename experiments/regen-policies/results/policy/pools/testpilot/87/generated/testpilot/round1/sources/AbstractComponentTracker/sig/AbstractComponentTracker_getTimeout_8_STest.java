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
        // Create a real‑method mock of the abstract class so we can invoke concrete methods.
        AbstractComponentTracker tracker = Mockito.mock(AbstractComponentTracker.class, Mockito.CALLS_REAL_METHODS);

        // By default the timeout should be the Logback default rescan period.
        assertEquals("Default timeout should match CoreConstants.DEFAULT_RESCAN_PERIOD",
                CoreConstants.DEFAULT_RESCAN_PERIOD, tracker.getTimeout());

        // Change the timeout using the public setter and verify the getter reflects the change.
        long customTimeout = 12_345L;
        tracker.setTimeout(customTimeout);
        assertEquals("Timeout after setter should be the custom value", customTimeout, tracker.getTimeout());
    }
}
