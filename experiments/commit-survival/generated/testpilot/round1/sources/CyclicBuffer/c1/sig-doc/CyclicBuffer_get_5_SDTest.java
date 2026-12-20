package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_get_5_SDTest {

    @Test
    public void testGet() {
        // Create a cyclic buffer with capacity 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Fill the buffer
        buffer.add("first");
        buffer.add("second");
        buffer.add("third");

        // The first call to get() should return the oldest element ("first")
        String firstOut = buffer.get();
        assertEquals("first", firstOut);

        // After removing the first element, the next oldest is "second"
        String secondOut = buffer.get();
        assertEquals("second", secondOut);

        // The buffer now contains only "third"
        String thirdOut = buffer.get();
        assertEquals("third", thirdOut);

        // The buffer is empty; further calls to get() should return null
        assertNull(buffer.get());
    }
}
