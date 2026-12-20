package ch.qos.logback.core.read;

import ch.qos.logback.core.read.CyclicBufferAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferAppender_setMaxSize_8_STest {

    @Test
    public void testSetMaxSize() {
        // Create the appender and start it so that the internal CyclicBuffer is initialised
        CyclicBufferAppender<Object> appender = new CyclicBufferAppender<>();
        appender.start();

        // Sanity‑check the default size (Logback uses 128 by default, but we only need it > 0)
        int defaultSize = appender.getMaxSize();
        assertTrue("Default max size should be positive", defaultSize > 0);

        // Append a single event and verify that it is stored
        appender.doAppend("first-event");
        assertEquals("Buffer should contain one element before size change", 1, appender.cyclicBuffer.length());

        // Change the maximum size
        int newSize = 5;
        appender.setMaxSize(newSize);

        // The appender must now report the new size
        assertEquals("Appender's reported max size must be updated", newSize, appender.getMaxSize());

        // The internal CyclicBuffer must have been recreated with the new size
        assertNotNull("CyclicBuffer should not be null after setMaxSize", appender.cyclicBuffer);
        assertEquals("CyclicBuffer's max size must match the new size", newSize, appender.cyclicBuffer.getMaxSize());

        // The buffer should be empty because a new CyclicBuffer was created
        assertEquals("CyclicBuffer should be empty after recreation", 0, appender.cyclicBuffer.length());
    }
}
