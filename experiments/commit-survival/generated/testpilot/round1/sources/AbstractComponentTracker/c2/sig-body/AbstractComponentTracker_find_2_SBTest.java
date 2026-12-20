package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.AbstractComponentTracker;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Tests for {@link AbstractComponentTracker#find(String)}.
 */
public class AbstractComponentTracker_find_2_SBTest {

    /**
     * Simple concrete implementation of {@link AbstractComponentTracker}
     * that stores entries in two maps (by key and by component) so that the
     * protected abstract methods can be exercised.
     */
    private static class TestTracker extends AbstractComponentTracker<Object> {

        private final Map<String, Entry<Object>> keyMap = new HashMap<>();
        private final Map<Object, Entry<Object>> componentMap = new IdentityHashMap<>();

        @Override
        protected void addToMaps(Entry<Object> entry) {
            keyMap.put(entry.key, entry);
            componentMap.put(entry.component, entry);
        }

        @Override
        protected Entry<Object> getFromEitherMap(String key) {
            return keyMap.get(key);
        }

        @Override
        protected Entry<Object> getFromEitherMap(Object component) {
            return componentMap.get(component);
        }

        @Override
        protected void removeFromMaps(Entry<Object> entry) {
            keyMap.remove(entry.key);
            componentMap.remove(entry.component);
        }
    }

    @Test
    public void testFind() {
        TestTracker tracker = new TestTracker();

        // Prepare a distinct component and associate it with a key.
        Object component = new Object();
        String key = "uniqueKey";

        // Initially, find should return null for any key.
        assertNull("find should return null when tracker is empty", tracker.find(key));

        // Add the component/key pair.
        tracker.add(component, key);

        // The same key should now retrieve the exact component instance.
        Object found = tracker.find(key);
        assertThat("find should return the component associated with the key",
                found, Matchers.sameInstance(component));

        // A different, unknown key must still return null.
        assertNull("find should return null for an unknown key", tracker.find("unknownKey"));
    }
}
