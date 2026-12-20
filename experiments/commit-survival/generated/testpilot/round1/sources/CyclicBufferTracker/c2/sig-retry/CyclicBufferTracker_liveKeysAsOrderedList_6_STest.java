package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;

/**
 * Tests for {@link CyclicBufferTracker#liveKeysAsOrderedList()}.
 */
public class CyclicBufferTracker_liveKeysAsOrderedList_6_STest {

    @Test
    public void testLiveKeysAsOrderedList() {
        // Create a tracker with a small buffer size (the size is irrelevant for this test)
        // Use an explicit generic constructor to avoid diamond‑operator inference issues.
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<String>(3);

        // Add three distinct keys
        tracker.add("first", "event1");
        tracker.add("second", "event2");
        tracker.add("third", "event3");

        // Remove the middle key
        tracker.remove("second");

        // Verify that the live keys are returned in insertion order, without the removed key
        List<String> keysAfterRemoval = tracker.liveKeysAsOrderedList();
        assertEquals("Expected exactly two live keys after removal", 2, keysAfterRemoval.size());
        assertEquals("first", keysAfterRemoval.get(0));
        assertEquals("third", keysAfterRemoval.get(1));

        // Add a new key after removal
        tracker.add("fourth", "event4");

        // Verify the ordering now includes the new key at the end
        List<String> keysAfterAddingNew = tracker.liveKeysAsOrderedList();
        assertThat("Live keys should be in insertion order",
                keysAfterAddingNew,
                Matchers.contains("first", "third", "fourth"));
    }
}
