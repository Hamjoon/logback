package ch.qos.logback.core.read;

import ch.qos.logback.core.read.CyclicBufferAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferAppender_get_5_STest {

    @Test
    public void testGet() {
        // Create a CyclicBufferAppender that stores simple String events
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        // Use a small buffer size so the test is fast and deterministic
        appender.setMaxSize(3);
        // The appender must be started before it can accept events
        appender.start();

        // Append three distinct events
        appender.doAppend("first");
        appender.doAppend("second");
        appender.doAppend("third");

        // Verify that get(i) returns the expected element in insertion order
        assertEquals("first",  appender.get(0));
        assertEquals("second", appender.get(1));
        assertEquals("third",  appender.get(2));

        // Index outside the current buffer length should return null
        assertNull(appender.get(3));
        assertNull(appender.get(-1));
    }
}
