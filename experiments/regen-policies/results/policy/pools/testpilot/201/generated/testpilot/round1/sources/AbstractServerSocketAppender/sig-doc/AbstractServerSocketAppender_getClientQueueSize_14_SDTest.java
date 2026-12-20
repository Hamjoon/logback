package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getClientQueueSize_14_SDTest {

    @Test
    public void testGetClientQueueSize() {
        // Create a minimal concrete implementation of the abstract class.
        AbstractServerSocketAppender<Object> appender = new AbstractServerSocketAppender<Object>() {
            @Override
            protected void startServer() {
                // no‑op for test
            }

            @Override
            protected void stopServer() {
                // no‑op for test
            }

            @Override
            protected void append(Object eventObject) {
                // no‑op for test
            }
        };

        // Verify that the default value is returned (the exact default is not asserted,
        // we only ensure that after setting a new value the getter reflects it).
        int newSize = 123;
        appender.setClientQueueSize(newSize);
        assertEquals("getClientQueueSize should return the value set via setClientQueueSize",
                     newSize, appender.getClientQueueSize());
    }
}
