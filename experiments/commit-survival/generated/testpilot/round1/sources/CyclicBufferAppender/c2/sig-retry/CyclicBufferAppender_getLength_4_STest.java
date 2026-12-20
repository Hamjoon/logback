package ch.qos.logback.core.read;

import ch.qos.logback.core.read.CyclicBufferAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferAppender_getLength_4_STest {

    @Test
    public void testGetLength() {
        // Create an appender and configure a custom buffer size
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        int maxSize = 7;
        appender.setMaxSize(maxSize);
        appender.start();

        // Initially the buffer is empty, so length should be 0
        assertEquals(0, appender.getLength());

        // Append exactly maxSize events and verify the length reflects the number of stored events
        for (int i = 0; i < maxSize; i++) {
            appender.doAppend("event-" + i);
        }
        assertEquals(maxSize, appender.getLength());

        // Append more events than the buffer can hold and ensure the length stays at maxSize
        for (int i = 0; i < 15; i++) {
            appender.doAppend("extra-" + i);
        }
        assertEquals(maxSize, appender.getLength());

        appender.stop();
    }
}
