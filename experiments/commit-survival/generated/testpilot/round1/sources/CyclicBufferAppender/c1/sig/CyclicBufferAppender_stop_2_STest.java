package ch.qos.logback.core.read;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferAppender_stop_2_STest {

    @Test
    public void testStop() {
        // Create a CyclicBufferAppender for generic Object events
        CyclicBufferAppender<Object> appender = new CyclicBufferAppender<>();

        // Start the appender so that the internal CyclicBuffer is created
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Append a couple of dummy events
        appender.append("event1");
        appender.append("event2");

        // Verify that the internal buffer contains the events
        CyclicBuffer<Object> buffer = appender.getCyclicBuffer();
        assertNotNull("CyclicBuffer should be non‑null after start()", buffer);
        assertEquals("Buffer should contain 2 events before stop()", 2, buffer.getLength());

        // Invoke stop()
        appender.stop();

        // After stop the appender must be marked as stopped
        assertFalse("Appender should not be started after stop()", appender.isStarted());

        // The buffer should be cleared
        assertEquals("Buffer should be empty after stop()", 0, buffer.getLength());
    }
}
