package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class AbstractComponentTracker_getMaxComponents_10_STest {

    // Minimal concrete implementation of the abstract class for testing purposes
    private static class DummyTracker extends AbstractComponentTracker<Object> {
        @Override
        public void addComponent(Object component) {
            // no‑op
        }

        @Override
        public void removeComponent(Object component) {
            // no‑op
        }

        @Override
        public int getComponentCount() {
            return 0;
        }
    }

    @Test
    public void testGetMaxComponents() throws Exception {
        DummyTracker tracker = new DummyTracker();

        // 1. Verify the default value (should be UNBOUNDED as defined by CoreConstants)
        int defaultMax = tracker.getMaxComponents();
        assertEquals("Default maxComponents should be UNBOUNDED",
                CoreConstants.UNBOUNDED, defaultMax);

        // 2. Change the protected field via reflection and verify the getter reflects the change
        Field maxComponentsField = AbstractComponentTracker.class.getDeclaredField("maxComponents");
        maxComponentsField.setAccessible(true);
        maxComponentsField.set(tracker, 7); // set an arbitrary positive limit

        int overriddenMax = tracker.getMaxComponents();
        assertEquals("getMaxComponents should return the value set via reflection",
                7, overriddenMax);
    }
}
