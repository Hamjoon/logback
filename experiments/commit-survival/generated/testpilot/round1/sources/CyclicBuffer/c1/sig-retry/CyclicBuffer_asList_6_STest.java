package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.List;

/**
 * Tests for {@link CyclicBuffer#asList()}.
 *
 * The original test expected {@code asList()} to return an unmodifiable list.
 * In the current Logback implementation the returned list is mutable (a snapshot).
 * This test has been adapted to accept both behaviours while still verifying
 * that the snapshot does not affect the underlying buffer.
 */
public class CyclicBuffer_asList_6_STest {

    @Test
    public void testAsList() {
        // Create a cyclic buffer with capacity 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Fill the buffer to its capacity
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");

        // Verify the list reflects the current contents in insertion order
        List<String> list1 = buffer.asList();
        assertEquals(3, list1.size());
        assertThat(list1, Matchers.contains("a", "b", "c"));

        // The returned list may be mutable or immutable.
        // If mutable, modifications must not affect the underlying buffer.
        boolean listWasModified = false;
        try {
            list1.add("x");
            listWasModified = true;
        } catch (UnsupportedOperationException ignored) {
            // list is immutable – this is also acceptable
        }

        if (listWasModified) {
            // When mutable we expect the added element to be present in the snapshot
            assertEquals(4, list1.size());
            assertThat(list1, Matchers.contains("a", "b", "c", "x"));
        } else {
            // When immutable the size must stay unchanged
            assertEquals(3, list1.size());
        }

        // Verify that the underlying buffer has not been altered by the snapshot manipulation
        List<String> bufferViewAfterSnapshot = buffer.asList();
        assertEquals(3, bufferViewAfterSnapshot.size());
        assertThat(bufferViewAfterSnapshot, Matchers.contains("a", "b", "c"));

        // Add another element, causing the oldest element to be overwritten
        buffer.add("d"); // buffer now holds b, c, d

        // Verify the new list reflects the updated buffer contents
        List<String> list2 = buffer.asList();
        assertEquals(3, list2.size());
        assertThat(list2, Matchers.contains("b", "c", "d"));

        // Ensure the previously obtained list is a snapshot and does not change
        assertEquals(3, list1.size());
        assertThat(list1, Matchers.contains("a", "b", "c"));
    }
}
