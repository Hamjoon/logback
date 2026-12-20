package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;

public class CyclicBuffer_asList_6_SBTest {

    @Test
    public void testAsList() {
        // Create a cyclic buffer with capacity 3 and add four elements.
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");
        buffer.add("d"); // This should evict "a"

        // Verify that asList returns the expected elements in order (oldest to newest).
        List<String> list = buffer.asList();
        assertEquals(3, list.size());
        assertThat(list, Matchers.contains("b", "c", "d"));

        // Ensure the returned list is a copy, not a view of the internal buffer.
        list.add("extra");
        assertEquals(4, list.size());               // the copy can be modified
        assertEquals(3, buffer.length());            // the buffer remains unchanged

        // Verify behavior on an empty buffer.
        CyclicBuffer<Integer> emptyBuffer = new CyclicBuffer<>(2);
        List<Integer> emptyList = emptyBuffer.asList();
        assertTrue(emptyList.isEmpty());
    }
}
