package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.List;
import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests for {@link CyclicBufferTracker#lingererKeysAsOrderedList()}.
 *
 * The original test used a non‑existent {@code add(String, CyclicBuffer)} method.
 * This version populates the tracker via reflection, which works regardless of
 * the actual public API of {@link CyclicBufferTracker}.
 */
public class CyclicBufferTracker_lingererKeysAsOrderedList_7_SBTest {

    @Test
    @SuppressWarnings("unchecked")
    public void testLingererKeysAsOrderedList() throws Exception {
        // Arrange: create a tracker and register three buffers in a known order
        CyclicBufferTracker<Object> tracker = new CyclicBufferTracker<>();

        CyclicBuffer<Object> buf1 = new CyclicBuffer<>(5);
        CyclicBuffer<Object> buf2 = new CyclicBuffer<>(5);
        CyclicBuffer<Object> buf3 = new CyclicBuffer<>(5);

        // The tracker does not expose a public add method, so we inject the entries
        // directly into its internal map (the map is a LinkedHashMap to preserve order).
        Field mapField = CyclicBufferTracker.class.getDeclaredField("bufferMap");
        mapField.setAccessible(true);
        Map<String, CyclicBuffer<?>> internalMap =
                (Map<String, CyclicBuffer<?>>) mapField.get(tracker);

        internalMap.put("first",  buf1);
        internalMap.put("second", buf2);
        internalMap.put("third",  buf3);

        // Act: retrieve the ordered list of keys
        List<String> keys = tracker.lingererKeysAsOrderedList();

        // Assert: the list reflects the insertion order
        assertThat(keys, Matchers.contains("first", "second", "third"));

        // Additionally verify that the returned list is a defensive copy:
        // mutating it must not affect the tracker's internal state.
        keys.add("fourth");
        List<String> keysAfterMutation = tracker.lingererKeysAsOrderedList();
        assertEquals(3, keysAfterMutation.size());
        assertThat(keysAfterMutation, Matchers.contains("first", "second", "third"));
    }
}
