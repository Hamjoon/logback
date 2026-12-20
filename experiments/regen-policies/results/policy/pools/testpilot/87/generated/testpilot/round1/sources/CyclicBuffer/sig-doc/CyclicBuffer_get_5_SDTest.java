package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_get_5_SDTest {

    @Test
    public void testGet() {
        // create a buffer with capacity 3 and fill it
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);
        buffer.add("first");
        buffer.add("second");
        buffer.add("third");

        // buffer should contain three elements
        assertEquals(3, buffer.length());

        // get() must return the oldest element and remove it
        String oldest = buffer.get();
        assertEquals("first", oldest);
        // after removal the length must be reduced
        assertEquals(2, buffer.length());
        // the new oldest element is now at index 0
        assertEquals("second", buffer.get(0));

        // remove the second element
        String second = buffer.get();
        assertEquals("second", second);
        assertEquals(1, buffer.length());

        // remove the last element
        String third = buffer.get();
        assertEquals("third", third);
        assertEquals(0, buffer.length());

        // when the buffer is empty get() should return null
        assertNull(buffer.get());
    }
}
