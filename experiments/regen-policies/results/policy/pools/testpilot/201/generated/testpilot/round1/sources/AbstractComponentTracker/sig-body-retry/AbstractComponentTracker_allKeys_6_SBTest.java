package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Arrays;
import java.util.HashSet;

/**
 * Tests the {@link AbstractComponentTracker#allKeys()} method.
 * The test populates both the live and lingerers maps (via the public
 * {@code add} and {@code remove} methods) and verifies that the returned
 * set contains the union of the keys from both maps.
 */
public class AbstractComponentTracker_allKeys_6_SBTest {

    /**
     * Concrete implementation of {@link AbstractComponentTracker} that
     * makes the {@code add} and {@code remove} methods public and provides
     * a trivial {@code isComponentStale} implementation for testing.
     */
    private static class TestTracker extends AbstractComponentTracker<Object> {

        /** For the purpose of this test a component never becomes stale. */
        @Override
        protected boolean isComponentStale(Object component) {
            return false;
        }

        /** Expose the protected {@code add} method as public. */
        @Override
        public void add(String key, Object component) {
            super.add(key, component);
        }

        /** Expose the protected {@code remove} method as public. */
        @Override
        public void remove(String key) {
            super.remove(key);
        }
    }

    @Test
    public void testAllKeys() {
        // Create a concrete instance of the abstract class.
        TestTracker tracker = new TestTracker();

        // Populate the live map.
        tracker.add("liveKey1", new Object());
        tracker.add("liveKey2", new Object());

        // Populate the lingerers map: add then remove so the entry moves to lingerersMap.
        tracker.add("lingerKey1", new Object());
        tracker.remove("lingerKey1");

        // Invoke the method under test.
        Set<String> allKeys = tracker.allKeys();

        // Expected keys: two live + one lingerer.
        Set<String> expected = new HashSet<>(Arrays.asList("liveKey1", "liveKey2", "lingerKey1"));

        // Verify the size and content of the returned set.
        assertEquals("The union of live and lingerer keys should contain exactly three entries",
                     expected.size(), allKeys.size());
        assertTrue("Returned set should contain all expected keys", allKeys.containsAll(expected));
    }
}
