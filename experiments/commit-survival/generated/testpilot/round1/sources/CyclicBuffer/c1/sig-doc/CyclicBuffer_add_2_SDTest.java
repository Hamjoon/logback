package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_add_2_SDTest {

    @Test
    public void testAdd() {
        // create a buffer with capacity 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // initially empty
        assertEquals(0, buffer.getLength());

        // add first element
        buffer.add("a");
        assertEquals(1, buffer.getLength());
        assertEquals("a", buffer.get(0));

        // fill the buffer to its capacity
        buffer.add("b");
        buffer.add("c");
        assertEquals(3, buffer.getLength());
        assertEquals("a", buffer.get(0));
        assertEquals("b", buffer.get(1));
        assertEquals("c", buffer.get(2));

        // add one more element – this should overwrite the oldest ("a")
        buffer.add("d");
        assertEquals(3, buffer.getLength()); // still at max size
        assertEquals("b", buffer.get(0));
        assertEquals("c", buffer.get(1));
        assertEquals("d", buffer.get(2));

        // add another element to verify continuous overwriting
        buffer.add("e");
        assertEquals(3, buffer.getLength());
        assertEquals("c", buffer.get(0));
        assertEquals("d", buffer.get(1));
        assertEquals("e", buffer.get(2));
    }
}
