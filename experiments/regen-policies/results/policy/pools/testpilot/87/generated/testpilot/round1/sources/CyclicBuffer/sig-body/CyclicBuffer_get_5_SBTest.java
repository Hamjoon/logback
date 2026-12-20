package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_get_5_SBTest {

    @Test
    public void testGet() {
        // Create a buffer with capacity 3 and add three elements.
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);
        buffer.add("first");
        buffer.add("second");
        buffer.add("third");

        // Retrieve elements one by one and verify order.
        assertEquals("first", buffer.get());
        assertEquals("second", buffer.get());
        assertEquals("third", buffer.get());

        // Buffer is now empty; get() should return null.
        assertNull(buffer.get());

        // After being empty, we can reuse the buffer.
        buffer.add("new");
        assertEquals("new", buffer.get());
        assertNull(buffer.get());
    }
}
