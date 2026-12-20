package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_add_2_STest {

    @Test
    public void testAdd() {
        // Create a cyclic buffer with capacity 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Add three elements – should fill the buffer without overwriting
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");

        // Verify length and order
        assertEquals("Length after three adds", 3, buffer.getLength());
        assertEquals("First element", "a", buffer.get(0));
        assertEquals("Second element", "b", buffer.get(1));
        assertEquals("Third element", "c", buffer.get(2));

        // Add a fourth element – this should overwrite the oldest ("a")
        buffer.add("d");

        // Length must stay at maxSize (3) and order should shift
        assertEquals("Length after overwriting add", 3, buffer.getLength());
        assertEquals("First element after overwrite", "b", buffer.get(0));
        assertEquals("Second element after overwrite", "c", buffer.get(1));
        assertEquals("Third element after overwrite", "d", buffer.get(2));

        // Add two more elements to cause further overwrites
        buffer.add("e");
        buffer.add("f");

        // Verify final state: buffer should contain "d","e","f" in that order
        assertEquals("First element after two more overwrites", "d", buffer.get(0));
        assertEquals("Second element after two more overwrites", "e", buffer.get(1));
        assertEquals("Third element after two more overwrites", "f", buffer.get(2));
        assertEquals("Length remains constant", 3, buffer.getLength());
    }
}
