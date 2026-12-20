package ch.qos.logback.core.read;

import ch.qos.logback.core.read.CyclicBufferAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferAppender_get_5_STest {

    @Test
    public void testGet() {
        // Create an appender for String events and configure a small buffer size
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.setMaxSize(3);
        appender.start();

        // Fill the buffer up to its capacity
        appender.append("first");
        appender.append("second");
        appender.append("third");

        // Verify that the elements are returned in the order they were added
        assertEquals("first", appender.get(0));
        assertEquals("second", appender.get(1));
        assertEquals("third", appender.get(2));

        // Add one more element to cause the cyclic buffer to overwrite the oldest entry
        appender.append("fourth");

        // Now the buffer should contain "second", "third", "fourth"
        assertEquals("second", appender.get(0));
        assertEquals("third",  appender.get(1));
        assertEquals("fourth", appender.get(2));

        // Out‑of‑range indices must return null
        assertNull(appender.get(-1));
        assertNull(appender.get(3));
    }
}
