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
        // Create a cyclic buffer with capacity 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Fill the buffer with four elements, causing the first one to be overwritten
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");
        buffer.add("d"); // at this point the buffer should contain ["b","c","d"]

        // Retrieve the list view
        List<String> list = buffer.asList();

        // Verify size
        assertEquals("List size should match the buffer length", 3, list.size());

        // Verify ordering – the buffer should return elements from oldest to newest
        assertThat("asList should return the elements in correct order",
                list, Matchers.contains("b", "c", "d"));

        // Ensure that the returned list is a copy (modifying it does not affect the buffer)
        list.clear();
        assertEquals("Clearing the returned list must not affect the buffer length",
                3, buffer.length());
    }
}
