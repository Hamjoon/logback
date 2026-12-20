package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;

public class CyclicBufferTracker_liveKeysAsOrderedList_6_STest {

    @Test
    public void testLiveKeysAsOrderedList() {
        // Create a fresh tracker
        CyclicBufferTracker tracker = new CyclicBufferTracker();

        // Add events for two different keys – this also creates the underlying buffers
        tracker.add("firstKey", "event-1");
        tracker.add("secondKey", "event-2");

        // The live keys should be returned in the order the buffers were created
        List<String> initialKeys = tracker.liveKeysAsOrderedList();
        assertThat(initialKeys, contains("firstKey", "secondKey"));
        assertEquals(2, initialKeys.size());

        // Remove the first key completely; its buffer should no longer be considered live
        tracker.remove("firstKey");

        // Now only the second key should be reported
        List<String> afterRemoval = tracker.liveKeysAsOrderedList();
        assertThat(afterRemoval, contains("secondKey"));
        assertEquals(1, afterRemoval.size());

        // Adding a new key after removal should place it after the existing live key
        tracker.add("thirdKey", "event-3");
        List<String> finalKeys = tracker.liveKeysAsOrderedList();
        assertThat(finalKeys, contains("secondKey", "thirdKey"));
        assertEquals(2, finalKeys.size());
    }
}
