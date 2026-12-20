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

        // Verify that accessing an out‑of‑range index throws the expected exception
        try {
            buffer.get(3);
            fail("Expected IndexOutOfBoundsException for index 3");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        try {
            buffer.get(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }
}
