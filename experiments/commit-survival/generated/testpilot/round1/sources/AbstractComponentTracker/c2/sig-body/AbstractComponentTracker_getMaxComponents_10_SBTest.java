package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractComponentTracker#getMaxComponents()}.
 */
public class AbstractComponentTracker_getMaxComponents_10_SBTest {

    @Test
    public void testGetMaxComponents() {
        // Create a real‑method mock of the abstract class so that concrete methods
        // (including getMaxComponents / setMaxComponents) are executed.
        AbstractComponentTracker tracker = Mockito.mock(
                AbstractComponentTracker.class,
                Mockito.CALLS_REAL_METHODS);

        // Verify the default value (as defined in AbstractComponentTracker) is UNBOUNDED.
        assertEquals("Default maxComponents should be UNBOUNDED",
                CoreConstants.UNBOUNDED, tracker.getMaxComponents());

        // Change the maxComponents value via the public setter and verify the getter reflects it.
        int newLimit = 7;
        tracker.setMaxComponents(newLimit);
        assertEquals("maxComponents should reflect the value set via setMaxComponents",
                newLimit, tracker.getMaxComponents());
    }
}
