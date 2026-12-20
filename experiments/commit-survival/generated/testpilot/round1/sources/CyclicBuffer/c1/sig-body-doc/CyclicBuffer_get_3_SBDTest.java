package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_get_3_SBDTest {

    @Test
    public void testGet() {
        // create a buffer that can hold three elements
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // fill the buffer without overflow
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");

        // normal indices – should return the elements in insertion order
        assertEquals("a", buffer.get(0));
        assertEquals("b", buffer.get(1));
        assertEquals("c", buffer.get(2));

        // out‑of‑range indices – should return null
        assertNull(buffer.get(-1));
        assertNull(buffer.get(3));

        // add a fourth element, causing the oldest element to be overwritten
        buffer.add("d"); // buffer now logically contains ["b","c","d"]

        // after wrap‑around, indices are shifted
        assertEquals("b", buffer.get(0));
        assertEquals("c", buffer.get(1));
        assertEquals("d", buffer.get(2));

        // out‑of‑range after wrap‑around still returns null
        assertNull(buffer.get(-1));
        assertNull(buffer.get(3));
    }
}
