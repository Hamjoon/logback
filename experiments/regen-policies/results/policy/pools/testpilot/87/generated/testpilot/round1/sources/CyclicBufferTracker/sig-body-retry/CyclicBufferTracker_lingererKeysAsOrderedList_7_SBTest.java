package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.List;

/**
 * Tests for {@link CyclicBufferTracker#lingererKeysAsOrderedList()}.
 */
public class CyclicBufferTracker_lingererKeysAsOrderedList_7_SBTest {

    @Test
    public void testLingererKeysAsOrderedList() {
        // Arrange: create a tracker and add three buffers with distinct keys.
        // Use raw types to avoid generic‑type‑parameter mismatches with the mock objects.
        CyclicBufferTracker tracker = new CyclicBufferTracker();

        CyclicBuffer buffer1 = Mockito.mock(CyclicBuffer.class);
        CyclicBuffer buffer2 = Mockito.mock(CyclicBuffer.class);
        CyclicBuffer buffer3 = Mockito.mock(CyclicBuffer.class);

        // The original API provides an `add(String, CyclicBuffer<?>)` method.
        // With raw types the compiler can resolve the call without needing a concrete type argument.
        tracker.add("first", buffer1);
        tracker.add("second", buffer2);
        tracker.add("third", buffer3);

        // Act: retrieve the ordered list of keys.
        List<String> keys = tracker.lingererKeysAsOrderedList();

        // Assert: the list reflects insertion order.
        assertThat("Keys should be returned in insertion order",
                keys, Matchers.contains("first", "second", "third"));

        // Assert: the returned list is a copy – mutating it does not affect the tracker.
        keys.add("fourth");
        List<String> keysAfterMutation = tracker.lingererKeysAsOrderedList();
        assertThat("Tracker's internal list must not contain the newly added element",
                keysAfterMutation, Matchers.not(Matchers.hasItem("fourth")));
    }
}
