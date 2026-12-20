package ch.qos.logback.core.read;

import ch.qos.logback.core.read.CyclicBufferAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferAppender_get_5_SBTest {

    @Test
    public void testGet() {
        // 1. When the appender is NOT started, get(int) must return null.
        CyclicBufferAppender<String> notStarted = new CyclicBufferAppender<>();
        assertNull("get should return null when the appender is not started", notStarted.get(0));

        // 2. When the appender is started, get(int) should return the buffered events.
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.setMaxSize(3);          // small buffer to test circular behaviour
        appender.start();

        // Fill the buffer with three events.
        appender.doAppend("event1");
        appender.doAppend("event2");
        appender.doAppend("event3");

        // Verify direct indexing.
        assertEquals("event1", appender.get(0));
        assertEquals("event2", appender.get(1));
        assertEquals("event3", appender.get(2));

        // Add a fourth event – this should overwrite the oldest entry (event1).
        appender.doAppend("event4");

        // After the overwrite the buffer should contain event2, event3, event4.
        assertEquals("event2", appender.get(0));
        assertEquals("event3", appender.get(1));
        assertEquals("event4", appender.get(2));

        // Index beyond the current size must yield null.
        assertNull("out‑of‑range index should return null", appender.get(3));
    }
}
