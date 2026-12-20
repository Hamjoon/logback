package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;

/**
 * Tests for {@link CyclicBuffer#asList()}.
 */
public class CyclicBuffer_asList_6_SBTest {

    @Test
    public void testAsList() {
        // Create a cyclic buffer with a capacity of 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Fill the buffer with more elements than its capacity to trigger overwriting
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");
        buffer.add("d"); // this should evict "a"

        // Obtain the list view
        List<String> list = buffer.asList();

        // Verify the size reflects the current number of elements (capacity)
        assertEquals(3, list.size());

        // Verify the order is the oldest-to-newest of the retained elements
        // After adding "a","b","c","d" the buffer should contain "b","c","d"
        assertThat(list, Matchers.contains("b", "c", "d"));

        // Ensure that the returned list is a copy, not the internal structure
        list.clear();
        // The buffer's length should remain unchanged
        assertEquals(3, buffer.length());
        // The buffer's asList after clearing the copy should still contain the original elements
        List<String> listAfterClear = buffer.asList();
        assertThat(listAfterClear, Matchers.contains("b", "c", "d"));
    }
}
