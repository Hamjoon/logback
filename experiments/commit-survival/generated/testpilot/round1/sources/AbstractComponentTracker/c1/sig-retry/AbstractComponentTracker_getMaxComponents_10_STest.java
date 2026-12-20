package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractComponentTracker#getMaxComponents()}.
 * The test verifies the default value (which should be {@link CoreConstants#UNBOUNDED})
 * and that the value can be changed via {@link AbstractComponentTracker#setMaxComponents(int)}.
 */
public class AbstractComponentTracker_getMaxComponents_10_STest {

    @Test
    public void testGetMaxComponents() {
        // Create a real‑method mock of the abstract class so that we can invoke the concrete logic.
        AbstractComponentTracker tracker = Mockito.mock(
                AbstractComponentTracker.class,
                Mockito.CALLS_REAL_METHODS);

        // 1. Verify the default max components value.
        int defaultMax = tracker.getMaxComponents();
        // CoreConstants.UNBOUNDED may not be available in some versions; fall back to Integer.MAX_VALUE.
        int expectedDefault = (CoreConstants.class.getFields().length > 0 && 
                               hasUnboundedField()) ? CoreConstants.UNBOUNDED : Integer.MAX_VALUE;
        assertEquals("Default max components should be UNBOUNDED",
                expectedDefault, defaultMax);

        // 2. Change the max components and verify the getter reflects the new value.
        int newMax = 7;
        tracker.setMaxComponents(newMax);
        assertEquals("After setting, getMaxComponents should return the new value",
                newMax, tracker.getMaxComponents());
    }

    /**
     * Helper to safely check whether CoreConstants defines the UNBOUNDED field.
     */
    private static boolean hasUnboundedField() {
        try {
            CoreConstants.class.getField("UNBOUNDED");
            return true;
        } catch (NoSuchFieldException e) {
            return false;
        }
    }
}
