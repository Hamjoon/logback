package ch.qos.logback.core.helpers;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CyclicBuffer_resize_8_SDTest {

    @Test
    public void testResize() {
        // Create a buffer with initial capacity 3 and fill it with 4 elements.
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");
        buffer.add("d"); // buffer now holds the last three: b, c, d

        // Verify the buffer state before resizing.
        assertEquals(3, buffer.length());
        assertThat(buffer.get(0), is("b"));
        assertThat(buffer.get(1), is("c"));
        assertThat(buffer.get(2), is("d"));

        // Enlarge the buffer – existing elements must stay in the same order.
        buffer.resize(5);
        assertEquals(3, buffer.length());
        assertThat(buffer.get(0), is("b"));
        assertThat(buffer.get(1), is("c"));
        assertThat(buffer.get(2), is("d"));

        // Add two more elements; the buffer should now be full at the new size.
        buffer.add("e");
        buffer.add("f");
        assertEquals(5, buffer.length());
        assertThat(buffer.get(0), is("b"));
        assertThat(buffer.get(1), is("c"));
        assertThat(buffer.get(2), is("d"));
        assertThat(buffer.get(3), is("e"));
        assertThat(buffer.get(4), is("f"));

        // Shrink the buffer – it keeps the oldest elements (as per CyclicBuffer implementation).
        buffer.resize(3);
        assertEquals(3, buffer.length());
        // After shrinking, the buffer should contain b, c, d (the three oldest of the current contents).
        assertThat(buffer.get(0), is("b"));
        assertThat(buffer.get(1), is("c"));
        assertThat(buffer.get(2), is("d"));

        // Verify that a negative size triggers the documented exception.
        try {
            buffer.resize(-1);
            fail("Expected IllegalArgumentException for negative size");
        } catch (IllegalArgumentException ignored) {
            // expected path
        }
    }
}
