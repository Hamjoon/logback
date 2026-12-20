package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link CyclicBufferTracker#liveKeysAsOrderedList()}.
 */
public class CyclicBufferTracker_liveKeysAsOrderedList_6_STest {

    @Test
    public void testLiveKeysAsOrderedList() {
        // Create a tracker that can hold at most 3 buffers
        CyclicBufferTracker tracker = new CyclicBufferTracker(3);

        // Populate it with three keys
        tracker.add("a", new CyclicBuffer<>(2));
        tracker.add("b", new CyclicBuffer<>(2));
        tracker.add("c", new CyclicBuffer<>(2));

        // The live keys should be returned in most‑recent‑first order
        List<String> firstSnapshot = tracker.liveKeysAsOrderedList();
        assertThat(firstSnapshot, Matchers.contains("c", "b", "a"));
        assertEquals(3, firstSnapshot.size());

        // Add a fourth key – this should evict the oldest key ("a")
        tracker.add("d", new CyclicBuffer<>(2));

        // Verify the new ordering and that the evicted key is no longer present
        List<String> secondSnapshot = tracker.liveKeysAsOrderedList();
        assertThat(secondSnapshot, Matchers.contains("d", "c", "b"));
        assertEquals(3, secondSnapshot.size());
        assertFalse("Evicted key 'a' should not be present", secondSnapshot.contains("a"));
    }
}
