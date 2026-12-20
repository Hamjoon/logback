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
     * Minimal concrete subclass of {@link AbstractComponentTracker}.
     *
     * <p>The abstract class requires an implementation of {@code isComponentStale(Object)}.
     * For the purpose of this test we simply return {@code false} (i.e. a component is never
     * considered stale).  The subclass also exposes the {@code add} and {@code remove}
     * operations so the test can manipulate the internal map without relying on package‑private
     * details.</p>
     */
    private static class TestTracker extends AbstractComponentTracker {

        /** No component is ever stale in this test scenario. */
        @Override
        protected boolean isComponentStale(Object component) {
            return false;
        }

        /** Delegate to the superclass' {@code add} method. */
        void add(String key, Object component) {
            super.add(key, component);
        }

        /** Delegate to the superclass' {@code remove} method. */
        void remove(String key) {
            super.remove(key);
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
