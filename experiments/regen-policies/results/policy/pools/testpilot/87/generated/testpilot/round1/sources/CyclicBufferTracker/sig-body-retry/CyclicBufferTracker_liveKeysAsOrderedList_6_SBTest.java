package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CyclicBufferTracker_liveKeysAsOrderedList_6_SBTest {

    @Test
    public void testLiveKeysAsOrderedList() {
        // Create a tracker (the default constructor takes no arguments)
        CyclicBufferTracker<Object> tracker = new CyclicBufferTracker<>();

        // Configure a small per‑key buffer size (the size does not affect the key ordering)
        tracker.setMaxSize(2);

        // Populate the tracker with three distinct keys in a known order
        tracker.add("first", new Object());
        tracker.add("second", new Object());
        tracker.add("third", new Object());

        // Verify that liveKeysAsOrderedList returns the keys in insertion order
        List<String> orderedKeys = tracker.liveKeysAsOrderedList();
        assertThat("Keys should be returned in insertion order",
                orderedKeys, contains("first", "second", "third"));

        // Remove the middle key and verify the ordering of the remaining keys
        tracker.remove("second");
        List<String> afterRemoval = tracker.liveKeysAsOrderedList();
        assertThat("After removal, remaining keys should preserve original order",
                afterRemoval, contains("first", "third"));
    }
}
