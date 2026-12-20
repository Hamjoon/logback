package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

/**
 * Tests the {@link AbstractComponentTracker#allKeys()} method.
 * The test populates the internal {@code liveMap} and {@code lingerersMap}
 * via reflection and verifies that the returned set is the union of both key sets.
 */
public class AbstractComponentTracker_allKeys_6_SBTest {

    @Test
    public void testAllKeys() throws Exception {
        // Create an anonymous concrete instance of the abstract class,
        // providing a trivial implementation of the abstract method.
        AbstractComponentTracker<Object> tracker = new AbstractComponentTracker<Object>() {
            @Override
            protected boolean isComponentStale(Object component) {
                // For the purpose of this test the staleness check is irrelevant.
                return false;
            }
        };

        // Access the protected liveMap field and add two entries
        Field liveMapField = AbstractComponentTracker.class.getDeclaredField("liveMap");
        liveMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> liveMap = (Map<String, Object>) liveMapField.get(tracker);
        liveMap.put("liveKey1", new Object());
        liveMap.put("liveKey2", new Object());

        // Access the protected lingerersMap field and add one entry
        Field lingerersMapField = AbstractComponentTracker.class.getDeclaredField("lingerersMap");
        lingerersMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> lingerersMap = (Map<String, Object>) lingerersMapField.get(tracker);
        lingerersMap.put("lingerKey1", new Object());

        // Invoke the method under test
        Set<String> allKeys = tracker.allKeys();

        // Verify that the union of both maps' keys is returned
        assertThat(allKeys, Matchers.containsInAnyOrder("liveKey1", "liveKey2", "lingerKey1"));
        assertEquals(3, allKeys.size());
    }
}
