package ch.qos.logback.core.helpers;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CyclicBuffer_add_2_STest {

    @Test
    public void testAdd() {
        // Create a cyclic buffer with a capacity of 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Add three elements – the buffer should be exactly full
        buffer.add("first");
        buffer.add("second");
        buffer.add("third");

        // Verify size and order
        assertEquals("Buffer length should be 3 after three adds", 3, buffer.length());
        assertThat(buffer.get(0), is("first"));
        assertThat(buffer.get(1), is("second"));
        assertThat(buffer.get(2), is("third"));

        // Add a fourth element – this should overwrite the oldest ("first")
        buffer.add("fourth");

        // Buffer should still report length 3
        assertEquals("Buffer length should remain 3 after overflow", 3, buffer.length());

        // Verify that the oldest element has been discarded and the order is correct
        assertThat(buffer.get(0), is("second")); // now the oldest
        assertThat(buffer.get(1), is("third"));
        assertThat(buffer.get(2), is("fourth"));
    }
}
