package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests the {@code endOfLife} behavior of {@link AbstractComponentTracker}.
 * <p>
 * A concrete subclass is created inside the test to provide an implementation
 * for the abstract {@code isComponentStale} method and to expose the protected
 * {@code startOfLife} and {@code endOfLife} methods as public wrappers.
 */
public class AbstractComponentTracker_endOfLife_4_STest {

    /**
     * Minimal concrete implementation of {@link AbstractComponentTracker}
     * for testing purposes.
     */
    private static class TestTracker extends AbstractComponentTracker {
        @Override
        protected boolean isComponentStale(Object component) {
            // For this test we never consider a component stale.
            return false;
        }

        /** Expose the protected {@code startOfLife} method. */
        public void start(String key, Object component) {
            super.startOfLife(key, component);
        }

        /** Expose the protected {@code endOfLife} method. */
        public void end(String key) {
            super.endOfLife(key);
        }
    }

    @Test
    public void testEndOfLife() throws Exception {
        // Create a concrete tracker instance.
        TestTracker tracker = new TestTracker();

        // Access the private 'components' map via reflection.
        Field componentsField = AbstractComponentTracker.class.getDeclaredField("components");
        componentsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> components = (Map<String, Object>) componentsField.get(tracker);

        // The map must be empty initially.
        assertTrue("components map should start empty", components.isEmpty());

        // Register a component.
        String key = "testKey";
        Object component = new Object();
        tracker.start(key, component);

        // Verify the component was added.
        assertThat("components map should contain the key after startOfLife", components,
                Matchers.hasKey(key));
        assertEquals("Stored component should be the same instance", component,
                components.get(key));

        // End the life of the registered component.
        tracker.end(key);

        // Verify the component was removed.
        assertThat("components map should no longer contain the key after endOfLife", components,
                Matchers.not(Matchers.hasKey(key)));
        assertTrue("components map should be empty after removal", components.isEmpty());

        // End of life with an unknown key must be a no‑op.
        tracker.end("unknownKey");
        assertTrue("components map should remain empty after unknown key", components.isEmpty());

        // End of life with a null key must not throw and must leave the map unchanged.
        try {
            tracker.end(null);
        } catch (Exception e) {
            fail("endOfLife(null) should not throw any exception, but got: " + e);
        }
        assertTrue("components map should still be empty after null key", components.isEmpty());
    }
}
