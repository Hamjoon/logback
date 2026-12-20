package ch.qos.logback.core.read;

import ch.qos.logback.core.read.CyclicBufferAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferAppender_getLength_4_STest {

    @Test
    public void testGetLength() {
        // Create an appender and configure a custom buffer size
        CyclicBufferAppender<Object> appender = new CyclicBufferAppender<>();
        int expectedLength = 7;
        appender.setMaxSize(expectedLength);
        appender.start();

        // Verify that getLength() reflects the configured size
        assertEquals(expectedLength, appender.getLength());

        // Append more events than the buffer can hold and ensure the length stays unchanged
        for (int i = 0; i < 15; i++) {
            appender.doAppend(new Object());
        }
        assertEquals(expectedLength, appender.getLength());

        appender.stop();
    }
}
