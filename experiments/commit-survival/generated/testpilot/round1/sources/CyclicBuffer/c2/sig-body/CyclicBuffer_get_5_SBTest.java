package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CyclicBuffer_get_5_SBTest {

    @Test
    public void testGet() {
        // Create a buffer with capacity 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // 1. Getting from an empty buffer should return null
        assertNull("Getting from an empty buffer should return null", buffer.get());

        // 2. Fill the buffer completely
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");

        // 3. Retrieve elements in FIFO order
        assertEquals("First retrieved element should be 'a'", "a", buffer.get());
        assertEquals("Second retrieved element should be 'b'", "b", buffer.get());

        // 4. Add more elements to cause the internal indices to wrap around
        buffer.add("d");
        buffer.add("e");

        // 5. The remaining elements should now be 'c', 'd', 'e' in that order
        assertEquals("Third retrieved element should be 'c'", "c", buffer.get());
        assertEquals("Fourth retrieved element should be 'd'", "d", buffer.get());
        assertEquals("Fifth retrieved element should be 'e'", "e", buffer.get());

        // 6. Buffer should be empty again
        assertNull("Buffer should be empty after all elements are retrieved", buffer.get());
    }
}
