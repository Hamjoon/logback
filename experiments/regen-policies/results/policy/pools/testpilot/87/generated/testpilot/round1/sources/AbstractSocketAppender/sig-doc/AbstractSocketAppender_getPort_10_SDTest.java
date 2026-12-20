package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getPort_10_SDTest {

    @Test
    public void testGetPort() {
        // Create a minimal concrete implementation of the abstract class
        AbstractSocketAppender<Object> appender = new AbstractSocketAppender<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }
        };

        // Verify the default port (the implementation uses 0 when not set)
        assertEquals(0, appender.getPort());

        // Set a specific port and verify that getPort returns the same value
        int firstPort = 12345;
        appender.setPort(firstPort);
        assertEquals(firstPort, appender.getPort());

        // Change the port again and verify the new value is returned
        int secondPort = 54321;
        appender.setPort(secondPort);
        assertEquals(secondPort, appender.getPort());
    }
}
