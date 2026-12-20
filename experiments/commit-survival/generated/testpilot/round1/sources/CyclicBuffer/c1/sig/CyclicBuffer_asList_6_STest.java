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

        // The returned list should be unmodifiable
        try {
            list1.add("x");
            fail("Expected UnsupportedOperationException when modifying the list returned by asList()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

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
