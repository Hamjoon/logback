package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.List;

/**
 * Tests for {@link CyclicBufferTracker#lingererKeysAsOrderedList()}.
 */
public class CyclicBufferTracker_lingererKeysAsOrderedList_7_SBTest {

    @Test
    public void testLingererKeysAsOrderedList() {
        // Arrange: create a tracker and register three buffers in a known order
        CyclicBufferTracker tracker = new CyclicBufferTracker();

        CyclicBuffer<Object> buf1 = new CyclicBuffer<>(5);
        CyclicBuffer<Object> buf2 = new CyclicBuffer<>(5);
        CyclicBuffer<Object> buf3 = new CyclicBuffer<>(5);

        tracker.add("first",  buf1);
        tracker.add("second", buf2);
        tracker.add("third",  buf3);

        // Act: retrieve the ordered list of keys
        List<String> keys = tracker.lingererKeysAsOrderedList();

        // Assert: the list reflects the insertion order
        assertThat(keys, Matchers.contains("first", "second", "third"));

        // Additionally verify that the returned list is a defensive copy:
        // mutating it must not affect the tracker's internal state.
        keys.add("fourth");
        List<String> keysAfterMutation = tracker.lingererKeysAsOrderedList();
        assertEquals(3, keysAfterMutation.size());
        assertThat(keysAfterMutation, Matchers.contains("first", "second", "third"));
    }
}
