package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class CyclicBufferTracker_liveKeysAsOrderedList_6_SBTest {

    @Test
    public void testLiveKeysAsOrderedList() {
        // Arrange: create a tracker and populate it with three distinct keys.
        CyclicBufferTracker tracker = new CyclicBufferTracker();

        // The public API that adds entries is getOrCreate(String key, int size).
        // It creates a CyclicBuffer for the given key if it does not already exist.
        tracker.getOrCreate("first", 5);
        tracker.getOrCreate("second", 5);
        tracker.getOrCreate("third", 5);

        // Act: retrieve the ordered list of live keys.
        List<String> liveKeys = tracker.liveKeysAsOrderedList();

        // Assert: the list contains exactly the three keys in insertion order.
        assertEquals("Expected three keys", 3, liveKeys.size());
        assertEquals("first", liveKeys.get(0));
        assertEquals("second", liveKeys.get(1));
        assertEquals("third", liveKeys.get(2));

        // Mutate the returned list and verify that the tracker’s internal state is unchanged.
        liveKeys.remove(0);
        List<String> liveKeysAfterMutation = tracker.liveKeysAsOrderedList();
        assertEquals("Tracker should still report three keys after external list mutation",
                3, liveKeysAfterMutation.size());
        assertEquals("first", liveKeysAfterMutation.get(0));
        assertEquals("second", liveKeysAfterMutation.get(1));
        assertEquals("third", liveKeysAfterMutation.get(2));
    }
}
