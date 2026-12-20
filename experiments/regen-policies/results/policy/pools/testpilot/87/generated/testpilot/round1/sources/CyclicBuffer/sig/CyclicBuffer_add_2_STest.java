package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_add_2_STest {

    @Test
    public void testAdd() {
        // create a buffer that can hold at most 3 elements
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // initially empty
        assertEquals(0, buffer.length());

        // add first element and verify state
        buffer.add("a");
        assertEquals(1, buffer.length());
        assertEquals("a", buffer.get(0));

        // fill the buffer to its capacity
        buffer.add("b");
        buffer.add("c");
        assertEquals(3, buffer.length());
        assertEquals("a", buffer.get(0));
        assertEquals("b", buffer.get(1));
        assertEquals("c", buffer.get(2));

        // add one more element – this should overwrite the oldest ("a")
        buffer.add("d");
        assertEquals(3, buffer.length());
        assertEquals("b", buffer.get(0));
        assertEquals("c", buffer.get(1));
        assertEquals("d", buffer.get(2));

        // add two more elements to cause further overwrites
        buffer.add("e");
        buffer.add("f");
        assertEquals(3, buffer.length());
        assertEquals("d", buffer.get(0));
        assertEquals("e", buffer.get(1));
        assertEquals("f", buffer.get(2));
    }
}
