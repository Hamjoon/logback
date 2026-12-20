package ch.qos.logback.core.read;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferAppender_start_1_STest {

    @Test
    public void testStart() {
        // Create the appender instance
        CyclicBufferAppender<Object> appender = new CyclicBufferAppender<>();

        // Configure a non‑default buffer size to make the effect observable
        int customSize = 10;
        appender.setBufferSize(customSize);

        // Before start() the appender must not be started and the buffer must be null
        assertFalse("Appender should not be started before start()", appender.isStarted());
        assertNull("Cyclic buffer should be null before start()", appender.getCyclicBuffer());

        // Invoke the method under test
        appender.start();

        // After start() the appender must be started
        assertTrue("Appender should be started after start()", appender.isStarted());

        // The cyclic buffer must be created and have the configured size
        CyclicBuffer<?> buffer = appender.getCyclicBuffer();
        assertNotNull("Cyclic buffer should be instantiated after start()", buffer);
        assertEquals("Cyclic buffer should have the configured max size",
                customSize, buffer.maxSize());
    }
}
