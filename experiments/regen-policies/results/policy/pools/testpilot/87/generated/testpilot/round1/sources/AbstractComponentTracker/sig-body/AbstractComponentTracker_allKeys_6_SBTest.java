package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;

/**
 * Tests the {@link AbstractComponentTracker#allKeys()} method.
 * The test creates a concrete subclass of {@code AbstractComponentTracker},
 * populates the protected {@code liveMap} and {@code lingerersMap},
 * and verifies that {@code allKeys()} returns the union of the two key sets.
 */
public class AbstractComponentTracker_allKeys_6_SBTest {

    @Test
    public void testAllKeys() {
        // Concrete subclass that exposes the protected maps for test setup
        class TestTracker extends AbstractComponentTracker<Object> {
            void putLive(String key, Object value) {
                liveMap.put(key, value);
            }

            void putLinger(String key, Object value) {
                lingerersMap.put(key, value);
            }
        }

        TestTracker tracker = new TestTracker();

        // Populate liveMap
        tracker.putLive("live1", new Object());
        tracker.putLive("common", new Object());

        // Populate lingerersMap
        tracker.putLinger("linger1", new Object());
        tracker.putLinger("common", new Object()); // same key appears in both maps

        // Invoke the method under test
        Set<String> keys = tracker.allKeys();

        // Verify that the result is the union of both key sets
        assertEquals("The union should contain exactly three distinct keys", 3, keys.size());
        assertTrue("Key from liveMap missing", keys.contains("live1"));
        assertTrue("Key from lingerersMap missing", keys.contains("linger1"));
        assertTrue("Common key missing", keys.contains("common"));
    }
}
