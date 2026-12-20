package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link AbstractComponentTracker#find(String)}.
 */
public class AbstractComponentTracker_find_2_SDTest {

    /**
     * A minimal concrete implementation of {@link AbstractComponentTracker}
     * for testing purposes.
     */
    private static class StringTracker extends AbstractComponentTracker<String> {

        @Override
        protected String getComponentName(String component) {
            // Simple implementation – just return the component itself.
            return component;
        }

        @Override
        protected boolean isComponentStale(String component) {
            // For the purpose of this test a component never becomes stale.
            return false;
        }

        /**
         * Expose the protected {@code add} method so the test can add entries.
         */
        public void add(String key, String component) {
            super.add(key, component);
        }
    }

    @Test
    public void testFind() {
        StringTracker tracker = new StringTracker();

        // 1. Finding a key that has never been added should return null.
        assertNull("find() should return null for unknown key", tracker.find("unknown"));

        // 2. Finding with a null key should also return null (no NPE).
        assertNull("find() should return null for null key", tracker.find(null));

        // 3. Add a component and verify that find returns it.
        String key = "myKey";
        String component = "myComponent";
        tracker.add(key, component);

        // Direct equality check.
        assertEquals("find() should return the component that was added", component, tracker.find(key));

        // 4. Verify that the returned object is the exact same instance.
        assertThat("find() should return the same instance stored", tracker.find(key), Matchers.sameInstance(component));
    }
}
