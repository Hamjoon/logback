package ch.qos.logback.core.helpers;

import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_get_5_STest {

    @Test
    public void testGet() {
        // 1. Verify that get() returns the oldest element currently stored.
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");
        // The buffer now contains [a, b, c] (in insertion order). get() should return the first (oldest) entry.
        assertEquals("a", buffer.get());

        // 2. Verify that after the buffer wraps, get() still returns the oldest element.
        buffer.add("d"); // buffer now holds [b, c, d] (a has been overwritten)
        assertEquals("b", buffer.get());

        // 3. Verify that calling get() on an empty buffer throws IndexOutOfBoundsException.
        CyclicBuffer<Integer> empty = new CyclicBuffer<>(2);
        try {
            empty.get();
            fail("Expected IndexOutOfBoundsException when calling get() on an empty CyclicBuffer");
        } catch (IndexOutOfBoundsException e) {
            // expected exception
        }
    }
}
