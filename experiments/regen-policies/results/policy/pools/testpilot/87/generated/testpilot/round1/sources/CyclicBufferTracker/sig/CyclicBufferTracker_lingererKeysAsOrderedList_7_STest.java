package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CyclicBufferTracker_lingererKeysAsOrderedList_7_STest {

    @Test
    public void testLingererKeysAsOrderedList() {
        // Create a tracker instance
        CyclicBufferTracker tracker = new CyclicBufferTracker();

        // Prepare three cyclic buffers (size 2 is enough for the test)
        CyclicBuffer<Object> buf1 = new CyclicBuffer<>(2);
        CyclicBuffer<Object> buf2 = new CyclicBuffer<>(2);
        CyclicBuffer<Object> buf3 = new CyclicBuffer<>(2);

        // Add the buffers under distinct keys – insertion order is first, second, third
        tracker.add("first", buf1);
        tracker.add("second", buf2);
        tracker.add("third", buf3);

        // 1. Verify that lingererKeysAsOrderedList returns the keys in insertion order
        List<String> orderedKeys = tracker.lingererKeysAsOrderedList();
        assertThat("The list should contain exactly three keys", orderedKeys, hasSize(3));
        assertThat("Keys must be returned in insertion order",
                orderedKeys, contains("first", "second", "third"));

        // 2. Verify that the returned list is a copy – mutating it must not affect the tracker
        orderedKeys.clear();
        List<String> afterMutation = tracker.lingererKeysAsOrderedList();
        assertThat("Tracker must still report three keys after external list mutation",
                afterMutation, contains("first", "second", "third"));

        // 3. Remove one key and ensure the list reflects the change and preserves order of the remaining keys
        tracker.remove("second");
        List<String> afterRemoval = tracker.lingererKeysAsOrderedList();
        assertThat("After removal, only two keys should remain", afterRemoval, hasSize(2));
        assertThat("Remaining keys must keep their original relative order",
                afterRemoval, contains("first", "third"));
    }
}
