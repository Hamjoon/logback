package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class CyclicBufferTracker_liveKeysAsOrderedList_6_STest {

    @Test
    public void testLiveKeysAsOrderedList() {
        // Create a tracker with default settings
        CyclicBufferTracker<Object> tracker = new CyclicBufferTracker<>();

        // Create three buffers (the third will stay empty initially)
        CyclicBuffer<Object> first  = tracker.getOrCreate("first", 2);
        CyclicBuffer<Object> second = tracker.getOrCreate("second", 2);
        CyclicBuffer<Object> third  = tracker.getOrCreate("third", 2);

        // Populate the first two buffers
        first.add("event-1");
        second.add("event-2");

        // Verify that liveKeysAsOrderedList returns only the non‑empty keys
        List<String> liveKeys = tracker.liveKeysAsOrderedList();
        assertEquals("Expected exactly two live keys", 2, liveKeys.size());
        assertEquals("first", liveKeys.get(0));
        assertEquals("second", liveKeys.get(1));

        // Now add an event to the previously empty buffer
        third.add("event-3");

        // The list should now contain all three keys, still preserving insertion order
        List<String> updatedLiveKeys = tracker.liveKeysAsOrderedList();
        assertEquals("Expected three live keys after populating 'third'", 3, updatedLiveKeys.size());
        assertEquals("first", updatedLiveKeys.get(0));
        assertEquals("second", updatedLiveKeys.get(1));
        assertEquals("third", updatedLiveKeys.get(2));
    }
}
