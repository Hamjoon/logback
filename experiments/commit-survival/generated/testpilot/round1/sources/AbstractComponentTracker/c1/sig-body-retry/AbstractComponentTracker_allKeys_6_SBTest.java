package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests the {@link AbstractComponentTracker#allKeys()} method.
 * The test creates a mock of the abstract class that calls real methods,
 * injects custom {@code liveMap} and {@code lingerersMap} instances via reflection,
 * populates them with overlapping and distinct keys and verifies that the
 * returned set is the union of both key sets and is independent of the internal maps.
 */
public class AbstractComponentTracker_allKeys_6_SBTest {

    @Test
    public void testAllKeys() throws Exception {
        // Create a mock that calls real methods for non‑abstract members
        @SuppressWarnings("unchecked")
        AbstractComponentTracker<Object> tracker =
                (AbstractComponentTracker<Object>) Mockito.mock(AbstractComponentTracker.class, Mockito.CALLS_REAL_METHODS);

        // Prepare the internal maps – they are declared as LinkedHashMap in the class,
        // so we must use the same concrete type to avoid IllegalArgumentException.
        Map<String, Object> liveMap = new LinkedHashMap<>();
        Map<String, Object> lingerersMap = new LinkedHashMap<>();

        // Inject the maps via reflection (they are protected fields in the abstract class)
        Field liveMapField = AbstractComponentTracker.class.getDeclaredField("liveMap");
        liveMapField.setAccessible(true);
        liveMapField.set(tracker, liveMap);

        Field lingerersMapField = AbstractComponentTracker.class.getDeclaredField("lingerersMap");
        lingerersMapField.setAccessible(true);
        lingerersMapField.set(tracker, lingerersMap);

        // Populate the maps:
        // liveMap: a, b
        // lingerersMap: b, c   (key 'b' overlaps)
        liveMap.put("a", new Object());
        liveMap.put("b", new Object());
        lingerersMap.put("b", new Object());
        lingerersMap.put("c", new Object());

        // Invoke the method under test
        Set<String> allKeys = tracker.allKeys();

        // Verify that the union contains exactly a, b, c
        assertEquals("Union should contain three distinct keys", 3, allKeys.size());
        assertThat(allKeys, Matchers.containsInAnyOrder("a", "b", "c"));

        // Verify that the returned set is a copy – mutating it does not affect the internal maps
        allKeys.remove("a");
        assertTrue("Internal liveMap must still contain key 'a' after external modification",
                liveMap.containsKey("a"));
        assertTrue("Internal lingerersMap must still contain key 'c' after external modification",
                lingerersMap.containsKey("c"));
    }
}
