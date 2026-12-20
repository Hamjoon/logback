package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class AbstractComponentTracker_setMaxComponents_11_SBTest {

    // Minimal concrete implementation to allow instantiation
    private static class DummyTracker extends AbstractComponentTracker {
        @Override
        public void addComponent(Object component) {
            // no‑op for testing
        }

        @Override
        public void removeComponent(Object component) {
            // no‑op for testing
        }
    }

    @Test
    public void testSetMaxComponents() throws Exception {
        DummyTracker tracker = new DummyTracker();

        // Verify the default value (should be UNBOUNDED)
        Field maxField = AbstractComponentTracker.class.getDeclaredField("maxComponents");
        maxField.setAccessible(true);
        int defaultMax = (int) maxField.get(tracker);
        assertEquals(CoreConstants.UNBOUNDED, defaultMax);

        // Change to a positive limit and verify
        tracker.setMaxComponents(10);
        int afterSet = (int) maxField.get(tracker);
        assertEquals(10, afterSet);

        // Reset to UNBOUNDED and verify again
        tracker.setMaxComponents(CoreConstants.UNBOUNDED);
        int afterReset = (int) maxField.get(tracker);
        assertEquals(CoreConstants.UNBOUNDED, afterReset);
    }
}
