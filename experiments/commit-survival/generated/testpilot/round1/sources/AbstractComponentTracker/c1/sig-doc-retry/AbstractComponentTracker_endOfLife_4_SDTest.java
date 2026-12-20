package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractComponentTracker_endOfLife_4_SDTest {

    /**
     * Concrete implementation of {@link AbstractComponentTracker} that
     * provides the required abstract methods and exposes the protected
     * {@code startOfLife} and {@code getComponent} methods via public
     * wrappers so that the test can interact with them.
     */
    private static class TestTracker extends AbstractComponentTracker {

        @Override
        protected String getComponentName(Object component) {
            // Simple name – just use {@code toString()}
            return component == null ? null : component.toString();
        }

        @Override
        protected boolean isComponentStale(Object component) {
            // For the purpose of this test we never consider a component stale
            return false;
        }

        /** Public wrapper for the protected {@code startOfLife}. */
        public void start(String key, Object component) {
            super.startOfLife(key, component);
        }

        /** Public wrapper for the protected {@code getComponent}. */
        public Object get(String key) {
            return super.getComponent(key);
        }
    }

    @Test
    public void testEndOfLife() {
        // Create a concrete instance of the abstract class
        TestTracker tracker = new TestTracker();

        String key = "testKey";
        String component = "myComponent";

        // Register the component – this uses startOfLife which is part of the protected API
        tracker.start(key, component);
        assertEquals("Component should be registered", component, tracker.get(key));

        // End of life for the registered component
        tracker.endOfLife(key);
        assertNull("Component should be removed after endOfLife", tracker.get(key));

        // Calling endOfLife again on the same (now absent) key must be a no‑op and must not throw
        tracker.endOfLife(key);
        assertNull("Component should still be absent after a second endOfLife call", tracker.get(key));
    }
}
