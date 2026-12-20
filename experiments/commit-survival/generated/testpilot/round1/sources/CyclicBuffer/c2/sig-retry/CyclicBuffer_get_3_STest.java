package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_get_3_STest {

    @Test
    public void testGet() {
        // Create a cyclic buffer with capacity 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Fill the buffer with more elements than its capacity to trigger wrap‑around
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");
        buffer.add("d"); // this should overwrite "a"

        // After the overwrite the logical order should be: "b", "c", "d"
        assertEquals("b", buffer.get(0));
        assertEquals("c", buffer.get(1));
        assertEquals("d", buffer.get(2));

        // The underlying implementation does not guard against indexes larger than the
        // current size – it simply wraps around. Therefore index 3 yields the same
        // element as index 0.
        assertEquals("b", buffer.get(3));

        // Accessing a negative index results in an ArrayIndexOutOfBoundsException
        try {
            buffer.get(-1);
            fail("Expected ArrayIndexOutOfBoundsException for negative index");
        } catch (ArrayIndexOutOfBoundsException e) {
            // expected
        }
    }
}
