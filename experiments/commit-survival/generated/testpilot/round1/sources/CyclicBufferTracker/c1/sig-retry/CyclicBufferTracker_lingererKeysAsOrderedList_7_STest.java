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
 */
public class CyclicBufferTracker_lingererKeysAsOrderedList_7_STest {

    @Test
    public void testLingererKeysAsOrderedList() throws Exception {
        // Arrange – create a tracker and three buffers
        CyclicBufferTracker tracker = new CyclicBufferTracker();
        CyclicBuffer<Object> buf1 = new CyclicBuffer<>(5);
        CyclicBuffer<Object> buf2 = new CyclicBuffer<>(5);
        CyclicBuffer<Object> buf3 = new CyclicBuffer<>(5);

        // The public add/remove methods are not available in the version under test,
        // so we manipulate the internal maps directly via reflection.
        // 1) Populate the internal map that holds the active buffers.
        Field mapField = CyclicBufferTracker.class.getDeclaredField("map");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, CyclicBuffer<?>> activeMap = (Map<String, CyclicBuffer<?>>) mapField.get(tracker);
        activeMap.put("key1", buf1);
        activeMap.put("key2", buf2);
        activeMap.put("key3", buf3);

        // 2) Simulate removal of the buffers – move them to the lingerer map.
        //    In the real implementation this is done by the remove() method,
        //    which also records a timestamp. Here we do it manually.
        activeMap.clear(); // buffers are no longer active

        // Manipulate the internal timestamps so we can predict the ordering
        Field lingererMapField = CyclicBufferTracker.class.getDeclaredField("lingererMap");
        lingererMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Long> lingererMap = (Map<String, Long>) lingererMapField.get(tracker);
        lingererMap.put("key1", 1_000L); // middle timestamp
        lingererMap.put("key2",   500L); // earliest timestamp
        lingererMap.put("key3", 1_500L); // latest timestamp

        // Act – retrieve the ordered list of lingerer keys
        List<String> orderedKeys = tracker.lingererKeysAsOrderedList();

        // Assert – keys should be ordered by their timestamps (ascending)
        assertThat(orderedKeys, Matchers.contains("key2", "key1", "key3"));
    }
}
