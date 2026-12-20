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

        tracker.add("key1", buf1);
        tracker.add("key2", buf2);
        tracker.add("key3", buf3);

        // Move the buffers to the lingerer map by removing them
        tracker.remove("key1");
        tracker.remove("key2");
        tracker.remove("key3");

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
