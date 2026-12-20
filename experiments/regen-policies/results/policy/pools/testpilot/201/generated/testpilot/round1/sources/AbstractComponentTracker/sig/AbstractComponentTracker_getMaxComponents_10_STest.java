package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractComponentTracker_getMaxComponents_10_STest {

    /**
     * Simple concrete subclass of {@link AbstractComponentTracker} used for testing.
     */
    private static class TestTracker extends AbstractComponentTracker {
        // No additional behaviour required for the test.
    }

    @Test
    public void testGetMaxComponents() {
        // By default the tracker should report {@link CoreConstants#UNBOUNDED}
        TestTracker tracker = new TestTracker();
        assertEquals("Default max components should be UNBOUNDED",
                CoreConstants.UNBOUNDED, tracker.getMaxComponents());

        // Change the limit and verify the getter reflects the new value
        int newLimit = 7;
        tracker.setMaxComponents(newLimit);
        assertEquals("After setting, max components should match the new limit",
                newLimit, tracker.getMaxComponents());

        // Setting it back to UNBOUNDED should also be reflected
        tracker.setMaxComponents(CoreConstants.UNBOUNDED);
        assertEquals("Setting back to UNBOUNDED should be reflected",
                CoreConstants.UNBOUNDED, tracker.getMaxComponents());
    }
}
