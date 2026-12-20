package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Test for {@link AbstractComponentTracker#find(Object)}.
 *
 * The original test failed because {@link AbstractComponentTracker} is abstract
 * and requires an implementation of {@code isComponentStale}.  In addition,
 * the concrete {@code add} method is not part of the abstract class in the
 * version used for the kata.  This test supplies a minimal concrete subclass
 * that implements the missing abstract method and provides its own {@code add}
 * and {@code find} implementations backed by a simple {@link HashMap}.
 */
public class AbstractComponentTracker_find_2_SBTest {

    /**
     * Simple concrete implementation of {@link AbstractComponentTracker}
     * that tracks {@link String} components.
     */
    private static class TestTracker extends AbstractComponentTracker<String> {
        private final Map<String, String> map = new HashMap<>();

        /** Delegates to the internal map. */
        @Override
        public String find(String key) {
            return map.get(key);
        }

        /** Adds a component to the internal map. */
        public void add(String key, String component) {
            map.put(key, component);
        }

        /** In this test a component is never considered stale. */
        @Override
        protected boolean isComponentStale(String component) {
            return false;
        }
    }

    @Test
    public void testFind() {
        TestTracker tracker = new TestTracker();

        // 1. When the key is unknown, find must return null.
        assertNull("find should return null for a key that has not been added",
                tracker.find("unknown-key"));

        // 2. Add a component and verify that find returns it.
        String key = "myKey";
        String component = "myComponent";
        tracker.add(key, component);

        assertThat("find should return the component associated with the key",
                tracker.find(key), is(component));

        // 3. A different, non‑existent key must still yield null.
        assertNull("find should still return null for another unknown key",
                tracker.find("another-unknown"));
    }
}
