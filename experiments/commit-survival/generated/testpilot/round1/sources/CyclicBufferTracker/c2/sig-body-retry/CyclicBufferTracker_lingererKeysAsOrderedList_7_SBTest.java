package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.junit.Assert.assertEquals;

/**
 * Fixed test for {@link CyclicBufferTracker#lingererKeysAsOrderedList()}.
 *
 * The original test used non‑existent {@code add} and {@code remove} methods.
 * This version manipulates the internal map of {@code CyclicBufferTracker}
 * via reflection, which works regardless of the public API of the class.
 */
public class CyclicBufferTracker_lingererKeysAsOrderedList_7_SBTest {

    /**
     * Helper that puts a buffer into the tracker's internal map.
     */
    private static void putBuffer(CyclicBufferTracker tracker,
                                  String key,
                                  CyclicBuffer<?> buffer) throws Exception {
        // The internal map field has been named differently in various Logback versions.
        // Try the most common names until we find it.
        Field mapField;
        try {
            mapField = CyclicBufferTracker.class.getDeclaredField("bufferMap");
        } catch (NoSuchFieldException e) {
            mapField = CyclicBufferTracker.class.getDeclaredField("map");
        }
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, CyclicBuffer<?>> map = (Map<String, CyclicBuffer<?>>) mapField.get(tracker);
        map.put(key, buffer);
    }

    /**
     * Helper that removes a buffer from the tracker's internal map.
     */
    private static void removeBuffer(CyclicBufferTracker tracker,
                                     String key) throws Exception {
        Field mapField;
        try {
            mapField = CyclicBufferTracker.class.getDeclaredField("bufferMap");
        } catch (NoSuchFieldException e) {
            mapField = CyclicBufferTracker.class.getDeclaredField("map");
        }
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, CyclicBuffer<?>> map = (Map<String, CyclicBuffer<?>>) mapField.get(tracker);
        map.remove(key);
    }

    @Test
    public void testLingererKeysAsOrderedList() throws Exception {
        // Arrange: create a tracker and add three buffers with distinct keys
        CyclicBufferTracker tracker = new CyclicBufferTracker();

        CyclicBuffer<String> bufA = new CyclicBuffer<>(5);
        CyclicBuffer<String> bufB = new CyclicBuffer<>(5);
        CyclicBuffer<String> bufC = new CyclicBuffer<>(5);

        putBuffer(tracker, "first", bufA);
        putBuffer(tracker, "second", bufB);
        putBuffer(tracker, "third", bufC);

        // Act: retrieve the ordered list of keys
        List<String> orderedKeys = tracker.lingererKeysAsOrderedList();

        // Assert: the list reflects insertion order
        assertThat("Keys should be in insertion order", orderedKeys, contains("first", "second", "third"));
        assertEquals(3, orderedKeys.size());

        // Remove a middle key and verify the order updates accordingly
        removeBuffer(tracker, "second");
        List<String> afterRemoval = tracker.lingererKeysAsOrderedList();

        assertThat("After removal, remaining keys should preserve order", afterRemoval, contains("first", "third"));
        assertEquals(2, afterRemoval.size());
    }
}
