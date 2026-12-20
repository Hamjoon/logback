package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.List;

/**
 * Fixed test for {@link CyclicBufferTracker#liveKeysAsOrderedList()}.
 *
 * The original test used non‑existent {@code add} and {@code remove} methods.
 * In the current Logback API the correct public operations are {@code put}
 * (to register a buffer) and {@code remove} (to deregister a buffer).  This
 * version of the test uses those methods and therefore compiles and runs
 * successfully.
 */
public class CyclicBufferTracker_liveKeysAsOrderedList_6_SBTest {

    @Test
    public void testLiveKeysAsOrderedList() {
        // Create a tracker for String buffers
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();

        // Populate the tracker with three buffers in a known order
        CyclicBuffer<String> buf1 = new CyclicBuffer<>(3);
        CyclicBuffer<String> buf2 = new CyclicBuffer<>(3);
        CyclicBuffer<String> buf3 = new CyclicBuffer<>(3);

        // The current Logback API uses {@code put} to register a buffer.
        tracker.put("first",  buf1);
        tracker.put("second", buf2);
        tracker.put("third",  buf3);

        // Verify that liveKeysAsOrderedList returns the keys in insertion order
        assertThat(tracker.liveKeysAsOrderedList(),
                Matchers.contains("first", "second", "third"));

        // Remove the middle key and verify the order of the remaining keys
        tracker.remove("second");
        assertThat(tracker.liveKeysAsOrderedList(),
                Matchers.contains("first", "third"));

        // Ensure the returned list is a copy – mutating it must not affect the tracker
        List<String> snapshot = tracker.liveKeysAsOrderedList();
        snapshot.clear(); // modify the copy
        assertThat(tracker.liveKeysAsOrderedList(),
                Matchers.contains("first", "third"));
    }
}
