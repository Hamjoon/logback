package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBuffer_clear_1_SBTest {

    @Test
    public void testClear() {
        // Create a buffer with a small capacity and fill it partially
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);
        buffer.add("first");
        buffer.add("second");
        assertEquals("Buffer should contain two elements before clear", 2, buffer.length());

        // Invoke clear and verify the buffer is empty
        buffer.clear();
        assertEquals("Buffer should be empty after clear", 0, buffer.length());

        // Verify that the buffer can be reused after clearing
        buffer.add("third");
        assertEquals("Buffer should contain one element after adding post‑clear", 1, buffer.length());
        assertEquals("The element after clear should be the one just added", "third", buffer.get());
    }
}
