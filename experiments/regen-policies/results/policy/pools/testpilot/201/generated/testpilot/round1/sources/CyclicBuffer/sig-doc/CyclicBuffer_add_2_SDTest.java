package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_add_2_SDTest {

    @Test
    public void testAdd() {
        // Create a cyclic buffer with a capacity of 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Fill the buffer to its capacity
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");

        // Verify length and ordering
        assertEquals("Buffer length should be 3 after three adds", 3, buffer.getLength());
        assertEquals("First element should be 'a'", "a", buffer.get(0));
        assertEquals("Second element should be 'b'", "b", buffer.get(1));
        assertEquals("Third element should be 'c'", "c", buffer.get(2));

        // Add a fourth element, which should overwrite the oldest ('a')
        buffer.add("d");

        // Length stays the same, but the contents shift
        assertEquals("Buffer length should remain 3 after overwrite", 3, buffer.getLength());
        assertEquals("Oldest element should now be 'b'", "b", buffer.get(0));
        assertEquals("Middle element should be 'c'", "c", buffer.get(1));
        assertEquals("Newest element should be 'd'", "d", buffer.get(2));

        // Add two more elements to cause further overwrites
        buffer.add("e");
        buffer.add("f");

        // Expected contents: "d", "e", "f"
        assertEquals("After two more adds, oldest should be 'd'", "d", buffer.get(0));
        assertEquals("Middle should be 'e'", "e", buffer.get(1));
        assertEquals("Newest should be 'f'", "f", buffer.get(2));
    }
}
