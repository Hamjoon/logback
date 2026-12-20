package ch.qos.logback.core.helpers;

import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_get_5_SBDTest {

    @Test
    public void testGet() {
        // create a buffer with capacity 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // fill the buffer
        buffer.add("first");
        buffer.add("second");
        buffer.add("third");

        // retrieve elements in FIFO order
        assertEquals("first", buffer.get());
        assertEquals("second", buffer.get());

        // after two removals, add a new element to test wrap‑around handling
        buffer.add("fourth");

        // the next element should be the one that was still in the buffer ("third")
        assertEquals("third", buffer.get());

        // then the element that was just added
        assertEquals("fourth", buffer.get());

        // the buffer is now empty – get() should return null
        assertNull(buffer.get());
    }
}
