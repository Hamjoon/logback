package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import java.util.List;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.junit.Assert.*;

public class CyclicBufferTracker_lingererKeysAsOrderedList_7_SBTest {

    @Test
    public void testLingererKeysAsOrderedList() {
        // Arrange: create a tracker and add three buffers with distinct keys
        CyclicBufferTracker tracker = new CyclicBufferTracker();

        CyclicBuffer<String> bufA = new CyclicBuffer<>(5);
        CyclicBuffer<String> bufB = new CyclicBuffer<>(5);
        CyclicBuffer<String> bufC = new CyclicBuffer<>(5);

        tracker.add("first", bufA);
        tracker.add("second", bufB);
        tracker.add("third", bufC);

        // Act: retrieve the ordered list of keys
        List<String> orderedKeys = tracker.lingererKeysAsOrderedList();

        // Assert: the list reflects insertion order
        assertThat("Keys should be in insertion order", orderedKeys, contains("first", "second", "third"));
        assertEquals(3, orderedKeys.size());

        // Remove a middle key and verify the order updates accordingly
        tracker.remove("second");
        List<String> afterRemoval = tracker.lingererKeysAsOrderedList();

        assertThat("After removal, remaining keys should preserve order", afterRemoval, contains("first", "third"));
        assertEquals(2, afterRemoval.size());
    }
}
