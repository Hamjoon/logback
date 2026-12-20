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
public class CyclicBufferTracker_lingererKeysAsOrderedList_7_STest {

    @Test
    public void testLingererKeysAsOrderedList() {
        // Create the tracker
        CyclicBufferTracker tracker = new CyclicBufferTracker();

        // Mock three cyclic buffers
        CyclicBuffer<?> bufA = Mockito.mock(CyclicBuffer.class);
        CyclicBuffer<?> bufB = Mockito.mock(CyclicBuffer.class);
        CyclicBuffer<?> bufC = Mockito.mock(CyclicBuffer.class);

        // Add the buffers under distinct keys
        tracker.add("a", bufA);
        tracker.add("b", bufB);
        tracker.add("c", bufC);

        // Remove two of them – the order of removal should be reflected
        // in the lingerer list.
        tracker.remove("b");
        tracker.remove("a");

        // Retrieve the ordered list of lingerer keys
        List<String> lingererKeys = tracker.lingererKeysAsOrderedList();

        // Verify that the list contains the removed keys in the exact order
        // they were removed and does not contain the still‑active key.
        assertThat(lingererKeys, Matchers.contains("b", "a"));
        assertFalse("Key 'c' should not be present in the lingerer list", lingererKeys.contains("c"));
    }
}
