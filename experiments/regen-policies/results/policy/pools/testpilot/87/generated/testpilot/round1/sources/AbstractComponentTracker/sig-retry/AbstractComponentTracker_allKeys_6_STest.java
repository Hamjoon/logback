package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Set;

/**
 * Tests for {@link AbstractComponentTracker#allKeys()}.
 */
public class AbstractComponentTracker_allKeys_6_STest {

    /**
     * Minimal concrete implementation of {@link AbstractComponentTracker}
     * that makes the protected API usable for the test.
     */
    private static class TestTracker extends AbstractComponentTracker {

        /** No‑op implementation – we never consider a component stale in this test. */
        @Override
        protected boolean isComponentStale(Object component) {
            return false;
        }

        /** No‑op hook – not needed for the test. */
        @Override
        protected void componentRemoved(String key, Object component) {
            // no‑op
        }

        /** Expose the protected {@code addComponent} method. */
        public void add(String key, Object component) {
            super.addComponent(key, component);
        }

        /** Expose the protected {@code removeComponent} method. */
        public void remove(String key) {
            super.removeComponent(key);
        }
    }

    @Test
    public void testAllKeys() {
        // Create a concrete instance of the abstract class.
        TestTracker tracker = new TestTracker();

        // Populate the tracker with a few components.
        tracker.add("alpha", new Object());
        tracker.add("beta", new Object());
        tracker.add("gamma", new Object());

        // Retrieve the set of keys.
        Set<String> keys = tracker.allKeys();

        // Verify that all expected keys are present.
        assertEquals("Expected three keys in the set", 3, keys.size());
        assertThat("Keys should contain exactly the added identifiers",
                keys, Matchers.containsInAnyOrder("alpha", "beta", "gamma"));

        // Verify that the returned set reflects subsequent modifications.
        tracker.remove("beta");
        assertFalse("Removed key should no longer be present", keys.contains("beta"));
        assertEquals("Set size should shrink after removal", 2, keys.size());
    }
}
