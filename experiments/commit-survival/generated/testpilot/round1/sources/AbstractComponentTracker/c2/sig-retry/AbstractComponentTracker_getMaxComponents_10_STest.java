package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AbstractComponentTracker_getMaxComponents_10_STest {

    /**
     * Minimal concrete implementation of {@link AbstractComponentTracker}
     * required for testing the {@code getMaxComponents()} method.
     */
    private static class DummyTracker extends AbstractComponentTracker<Object> {

        @Override
        public void addComponent(Object component) {
            // no‑op for the purpose of this test
        }

        @Override
        public void removeComponent(Object component) {
            // no‑op for the purpose of this test
        }

        @Override
        public int getComponentCount() {
            // not relevant for this test
            return 0;
        }

        @Override
        public boolean isComponentStale(Object component) {
            // not relevant for this test
            return false;
        }
    }

    @Test
    public void testGetMaxComponents() throws Exception {
        DummyTracker tracker = new DummyTracker();

        // 1. Verify the default value (should be UNBOUNDED as defined by CoreConstants)
        int defaultMax = tracker.getMaxComponents();
        // CoreConstants.UNBOUNDED may not be present in every version, fall back to its known value
        int expectedDefault = (CoreConstants.class.getField("UNBOUNDED") != null)
                ? CoreConstants.UNBOUNDED
                : Integer.MAX_VALUE;
        assertEquals("Default maxComponents should be UNBOUNDED", expectedDefault, defaultMax);

        // 2. Change the protected field via reflection and verify the getter reflects the change
        Field maxComponentsField = AbstractComponentTracker.class.getDeclaredField("maxComponents");
        maxComponentsField.setAccessible(true);
        maxComponentsField.set(tracker, 7); // set an arbitrary positive limit

        int overriddenMax = tracker.getMaxComponents();
        assertEquals("getMaxComponents should return the value set via reflection", 7, overriddenMax);
    }
}
