package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.AbstractComponentTracker;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link AbstractComponentTracker#find(String)}.
 */
public class AbstractComponentTracker_find_2_SBDTest {

    /**
     * Simple concrete implementation of {@link AbstractComponentTracker}
     * that stores components in two maps (by name and by component instance).
     */
    private static class TestTracker extends AbstractComponentTracker<String> {

        private final Map<String, Entry<String>> nameMap = new HashMap<>();
        private final Map<String, Entry<String>> componentMap = new HashMap<>();

        @Override
        protected Entry<String> getFromEitherMap(Object key) {
            if (key instanceof String) {
                // first try the name‑to‑entry map
                Entry<String> e = nameMap.get(key);
                if (e != null) {
                    return e;
                }
                // then try the component‑to‑entry map (key is the component itself)
                return componentMap.get(key);
            }
            return null;
        }

        @Override
        protected void putEntry(String key, Entry<String> entry) {
            nameMap.put(key, entry);
            componentMap.put(entry.component, entry);
        }

        @Override
        protected void removeEntry(String key) {
            Entry<String> entry = nameMap.remove(key);
            if (entry != null) {
                componentMap.remove(entry.component);
            }
        }
    }

    @Test
    public void testFind() {
        TestTracker tracker = new TestTracker();

        // add a component and verify that find returns it
        tracker.add("myKey", "myComponent");
        assertEquals("myComponent", tracker.find("myKey"));

        // a key that has never been added should return null
        assertNull(tracker.find("unknownKey"));

        // after removal the key should also return null
        tracker.remove("myKey");
        assertNull(tracker.find("myKey"));
    }
}
