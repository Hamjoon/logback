package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_resize_8_STest {

    @Test
    public void testResize() {
        // -----------------------------------------------------------------
        // 1. Create a buffer of size 3 and fill it completely.
        // -----------------------------------------------------------------
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");

        // Verify initial state
        assertEquals(3, buffer.length());
        assertEquals("a", buffer.get(0));
        assertEquals("b", buffer.get(1));
        assertEquals("c", buffer.get(2));

        // -----------------------------------------------------------------
        // 2. Resize to a larger capacity (5) and ensure existing elements
        //    are preserved and the new capacity is usable.
        // -----------------------------------------------------------------
        buffer.resize(5);
        assertEquals(3, buffer.length());               // length unchanged
        assertEquals(5, buffer.getMaxSize());           // new max size
        assertEquals("a", buffer.get(0));
        assertEquals("b", buffer.get(1));
        assertEquals("c", buffer.get(2));

        // Add two more elements – now the buffer should be full (size 5)
        buffer.add("d");
        buffer.add("e");
        assertEquals(5, buffer.length());
        assertEquals("a", buffer.get(0));
        assertEquals("b", buffer.get(1));
        assertEquals("c", buffer.get(2));
        assertEquals("d", buffer.get(3));
        assertEquals("e", buffer.get(4));

        // -----------------------------------------------------------------
        // 3. Resize to a smaller capacity (3). The buffer must discard the
        //    newest elements and keep the oldest ones in order (as per the
        //    current Logback CyclicBuffer implementation).
        // -----------------------------------------------------------------
        buffer.resize(3);
        assertEquals(3, buffer.length());               // length trimmed
        assertEquals(3, buffer.getMaxSize());           // new max size

        // After shrinking, the buffer contains the three oldest entries:
        // "a", "b", "c"
        assertEquals("a", buffer.get(0));
        assertEquals("b", buffer.get(1));
        assertEquals("c", buffer.get(2));
    }
}
