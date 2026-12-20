package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CyclicBufferTracker_liveKeysAsOrderedList_6_SBTest {

    @Test
    public void testLiveKeysAsOrderedList() {
        // Create a tracker for String buffers
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();

        // Populate the tracker with three buffers in a known order
        CyclicBuffer<String> buf1 = new CyclicBuffer<>(3);
        CyclicBuffer<String> buf2 = new CyclicBuffer<>(3);
        CyclicBuffer<String> buf3 = new CyclicBuffer<>(3);
        tracker.add("first",  buf1);
        tracker.add("second", buf2);
        tracker.add("third",  buf3);

        // Verify that liveKeysAsOrderedList returns the keys in insertion order
        assertThat(tracker.liveKeysAsOrderedList(),
                Matchers.contains("first", "second", "third"));

        // Remove the middle key and verify the order of the remaining keys
        tracker.remove("second");
        assertThat(tracker.liveKeysAsOrderedList(),
                Matchers.contains("first", "third"));

        // Ensure the returned list is a copy – mutating it must not affect the tracker
        java.util.List<String> snapshot = tracker.liveKeysAsOrderedList();
        snapshot.clear(); // modify the copy
        assertThat(tracker.liveKeysAsOrderedList(),
                Matchers.contains("first", "third"));
    }
}
