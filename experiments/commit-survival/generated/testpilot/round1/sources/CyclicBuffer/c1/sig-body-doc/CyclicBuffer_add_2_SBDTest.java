package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_add_2_SBDTest {

    @Test
    public void testAdd() {
        // Create a cyclic buffer with capacity 3
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);

        // Fill the buffer completely
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");

        // Verify that the buffer holds the three inserted elements in order
        assertEquals(3, buffer.length());
        assertEquals("a", buffer.get(0));
        assertEquals("b", buffer.get(1));
        assertEquals("c", buffer.get(2));

        // Add a fourth element – this should overwrite the oldest entry ("a")
        buffer.add("d");

        // The buffer should still report a length of 3
        assertEquals(3, buffer.length());

        // The contents should now be "b", "c", "d" in that order
        assertEquals("b", buffer.get(0));
        assertEquals("c", buffer.get(1));
        assertEquals("d", buffer.get(2));

        // Add two more elements to force another wrap‑around
        buffer.add("e");
        buffer.add("f");

        // Expected order after the wrap‑around: "d", "e", "f"
        assertEquals("d", buffer.get(0));
        assertEquals("e", buffer.get(1));
        assertEquals("f", buffer.get(2));
    }
}
