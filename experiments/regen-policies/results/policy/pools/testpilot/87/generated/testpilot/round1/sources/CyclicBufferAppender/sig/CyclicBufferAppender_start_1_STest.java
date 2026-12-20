package ch.qos.logback.core.read;

import ch.qos.logback.core.read.CyclicBufferAppender;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferAppender_start_1_STest {

    @Test
    public void testStart() {
        // Create the appender with a concrete generic type
        CyclicBufferAppender<ILoggingEvent> appender = new CyclicBufferAppender<>();

        // Configure a known buffer size
        int expectedSize = 7;
        appender.setMaxSize(expectedSize);

        // Verify pre‑conditions
        assertFalse("Appender should not be started before start()", appender.isStarted());
        assertNull("Cyclic buffer must be null before start()", appender.getCyclicBuffer());

        // Invoke the method under test
        appender.start();

        // Verify post‑conditions
        assertTrue("Appender should be started after start()", appender.isStarted());

        CyclicBuffer<ILoggingEvent> buffer = appender.getCyclicBuffer();
        assertNotNull("Cyclic buffer must be created by start()", buffer);
        assertEquals("Cyclic buffer must have the configured max size", expectedSize, buffer.getMaxSize());
    }
}
