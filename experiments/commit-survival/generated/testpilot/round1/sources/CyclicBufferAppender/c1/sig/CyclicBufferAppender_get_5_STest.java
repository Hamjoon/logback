package ch.qos.logback.core.read;

import ch.qos.logback.core.read.CyclicBufferAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferAppender_get_5_STest {

    @Test
    public void testGet() {
        // Create a CyclicBufferAppender that stores String events
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.start();

        // Append two events
        appender.append("first");
        appender.append("second");

        // Verify that get(0) returns the first event and get(1) the second
        assertEquals("first", appender.get(0));
        assertEquals("second", appender.get(1));

        // Out‑of‑range indices should return null
        assertNull(appender.get(2));
        assertNull(appender.get(-1));

        appender.stop();
    }
}
