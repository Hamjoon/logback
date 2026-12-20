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
        // Create a cyclic buffer with capacity 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Fill the buffer with four elements, causing the first one to be overwritten
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");
        buffer.add("d"); // at this point the buffer should contain ["b","c","d"]

        // Retrieve the list view
        List<String> list = buffer.asList();

        // Verify size and order
        assertEquals(3, list.size());
        assertThat(list, Matchers.contains("b", "c", "d"));

        // Ensure the returned list is a copy – mutating it must not affect the buffer
        list.add("e");
        List<String> listAfterMutation = buffer.asList();
        assertEquals(3, listAfterMutation.size());
        assertThat(listAfterMutation, Matchers.contains("b", "c", "d"));
    }
}
