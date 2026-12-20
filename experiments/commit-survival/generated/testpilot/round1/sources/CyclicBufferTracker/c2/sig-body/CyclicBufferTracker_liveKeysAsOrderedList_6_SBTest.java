package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.util.List;

/**
 * Tests for {@link CyclicBufferTracker#liveKeysAsOrderedList()}.
 */
public class CyclicBufferTracker_liveKeysAsOrderedList_6_SBTest {

    @Test
    public void testLiveKeysAsOrderedList() {
        // Arrange: create a tracker and populate it with three distinct keys.
        CyclicBufferTracker tracker = new CyclicBufferTracker();

        CyclicBuffer<?> buffer1 = Mockito.mock(CyclicBuffer.class);
        CyclicBuffer<?> buffer2 = Mockito.mock(CyclicBuffer.class);
        CyclicBuffer<?> buffer3 = Mockito.mock(CyclicBuffer.class);

        // The tracker API provides an `add` method (as in the real Logback source).
        tracker.add("first", buffer1);
        tracker.add("second", buffer2);
        tracker.add("third", buffer3);

        // Act: obtain the live keys list.
        List<String> liveKeys = tracker.liveKeysAsOrderedList();

        // Assert: the list contains exactly the inserted keys in insertion order.
        assertThat(liveKeys, contains("first", "second", "third"));
        assertEquals(3, liveKeys.size());

        // Verify that the returned list is a copy – mutating it does not affect the tracker.
        liveKeys.remove("second");
        assertThat(liveKeys, not(contains("second")));

        // A fresh call must still return all three keys in the original order.
        List<String> liveKeysAfterMutation = tracker.liveKeysAsOrderedList();
        assertThat(liveKeysAfterMutation, contains("first", "second", "third"));
        assertEquals(3, liveKeysAfterMutation.size());

        // Also verify that the list instance is not the same as the internal collection.
        assertNotSame(liveKeys, liveKeysAfterMutation);
    }
}
