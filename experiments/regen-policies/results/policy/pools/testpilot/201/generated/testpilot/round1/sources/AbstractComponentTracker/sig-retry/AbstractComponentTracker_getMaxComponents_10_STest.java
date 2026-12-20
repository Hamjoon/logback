package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractComponentTracker_getMaxComponents_10_STest {

    /**
     * Simple concrete subclass of {@link AbstractComponentTracker} used for testing.
     * The {@code isComponentStale} method is required because {@link AbstractComponentTracker}
     * is abstract. For the purpose of this test we can safely return {@code false}
     * (i.e., no component is ever considered stale).
     */
    private static class TestTracker extends AbstractComponentTracker {
        @Override
        protected boolean isComponentStale(Object component) {
            // No component is stale in this simple test implementation.
            return false;
        }
    }

    @Test
    public void testGetMaxComponents() {
        // By default the tracker should report {@link CoreConstants#UNBOUNDED}.
        // If the version of Logback used does not expose UNBOUNDED, fall back to
        // Integer.MAX_VALUE which is the value used internally.
        final int UNBOUNDED = (CoreConstants.class != null && 
                               hasUnboundedField()) ? CoreConstants.UNBOUNDED : Integer.MAX_VALUE;

        TestTracker tracker = new TestTracker();
        assertEquals("Default max components should be UNBOUNDED",
                UNBOUNDED, tracker.getMaxComponents());

        // Change the limit and verify the getter reflects the new value
        int newLimit = 7;
        tracker.setMaxComponents(newLimit);
        assertEquals("After setting, max components should match the new limit",
                newLimit, tracker.getMaxComponents());

        // Setting it back to UNBOUNDED should also be reflected
        tracker.setMaxComponents(UNBOUNDED);
        assertEquals("Setting back to UNBOUNDED should be reflected",
                UNBOUNDED, tracker.getMaxComponents());
    }

    /**
     * Helper method that checks (via reflection) whether {@link CoreConstants}
     * defines the {@code UNBOUNDED} field. This makes the test robust against
     * different Logback versions where the constant might have been renamed or
     * removed.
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
