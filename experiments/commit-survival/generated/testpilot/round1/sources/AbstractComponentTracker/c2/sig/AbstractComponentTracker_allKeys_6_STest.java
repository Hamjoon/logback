package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Set;

/**
 * Tests for {@link AbstractComponentTracker#allKeys()}.
 */
public class AbstractComponentTracker_allKeys_6_STest {

    /**
     * A minimal concrete subclass exposing the protected add/remove methods of
     * {@link AbstractComponentTracker}. This allows us to manipulate the internal
     * component map without relying on any package‑private implementation details.
     */
    private static class TestTracker extends AbstractComponentTracker {
        void add(String key, Object component) {
            // The superclass defines this method as protected; we simply delegate.
            super.addComponent(key, component);
        }

        void remove(String key) {
            super.removeComponent(key);
        }
    }

    @Test
    public void testAllKeys() {
        // Arrange: create a tracker and populate it with three mock components.
        TestTracker tracker = new TestTracker();
        Object compA = Mockito.mock(Object.class);
        Object compB = Mockito.mock(Object.class);
        Object compC = Mockito.mock(Object.class);

        tracker.add("a", compA);
        tracker.add("b", compB);
        tracker.add("c", compC);

        // Act: retrieve the set of keys.
        Set<String> keys = tracker.allKeys();

        // Assert: the set contains exactly the three inserted keys.
        assertThat(keys, Matchers.containsInAnyOrder("a", "b", "c"));
        assertEquals(3, keys.size());

        // Act: remove one key and query again.
        tracker.remove("b");
        Set<String> keysAfterRemoval = tracker.allKeys();

        // Assert: the set now contains only the remaining keys.
        assertThat(keysAfterRemoval, Matchers.containsInAnyOrder("a", "c"));
        assertEquals(2, keysAfterRemoval.size());
    }
}
