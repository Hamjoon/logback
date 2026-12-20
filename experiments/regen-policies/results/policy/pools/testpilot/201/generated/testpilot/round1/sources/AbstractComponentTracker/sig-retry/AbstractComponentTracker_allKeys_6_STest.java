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
     * Simple concrete implementation of {@link AbstractComponentTracker}
     * that never treats a component as stale and exposes the protected
     * {@code addComponent} and {@code removeComponent} methods as public
     * wrappers for the purpose of testing.
     */
    private static class TestTracker extends AbstractComponentTracker {
        @Override
        protected boolean isComponentStale(Object component) {
            // For the test we consider no component ever stale.
            return false;
        }

        /** Public wrapper for the protected {@code addComponent}. */
        public void add(String key, Object component) {
            super.addComponent(key, component);
        }

        /** Public wrapper for the protected {@code removeComponent}. */
        public void remove(String key) {
            super.removeComponent(key);
        }

        /** Public wrapper for {@code allKeys()} (already public, but kept for symmetry). */
        public Set<String> keys() {
            return super.allKeys();
        }
    }

    @Test
    public void testAllKeys() {
        // Create a concrete instance of the abstract class.
        TestTracker tracker = new TestTracker();

        // Initially the set of keys must be empty.
        Set<String> initialKeys = tracker.keys();
        assertTrue("Initial key set should be empty", initialKeys.isEmpty());

        // Add two components with distinct keys.
        String key1 = "firstKey";
        String key2 = "secondKey";
        Object component1 = new Object();
        Object component2 = new Object();

        tracker.add(key1, component1);
        tracker.add(key2, component2);

        // Verify that both keys are present.
        Set<String> keysAfterAdd = tracker.keys();
        assertEquals("There should be exactly two keys after addition", 2, keysAfterAdd.size());
        assertThat("Keys should contain both added keys", keysAfterAdd,
                Matchers.containsInAnyOrder(key1, key2));

        // Remove one key and verify the set updates accordingly.
        tracker.remove(key1);
        Set<String> keysAfterRemove = tracker.keys();
        assertEquals("There should be exactly one key after removal", 1, keysAfterRemove.size());
        assertTrue("Remaining key set should contain the second key", keysAfterRemove.contains(key2));
        assertFalse("Remaining key set should not contain the removed key", keysAfterRemove.contains(key1));
    }
}
