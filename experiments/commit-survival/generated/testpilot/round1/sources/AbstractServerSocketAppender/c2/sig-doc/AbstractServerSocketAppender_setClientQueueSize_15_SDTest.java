package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link AbstractServerSocketAppender#setClientQueueSize(int)}.
 */
public class AbstractServerSocketAppender_setClientQueueSize_15_SDTest {

    @Test
    public void testSetClientQueueSize() {
        // Create a minimal concrete implementation of the abstract class.
        AbstractServerSocketAppender<Object> appender = new AbstractServerSocketAppender<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            protected void startServer() {
                // no‑op for testing
            }

            @Override
            protected void stopServer() {
                // no‑op for testing
            }

            @Override
            protected void buildServerSocketFactory() {
                // no‑op for testing
            }
        };

        // The default queue size is defined in the class (normally 256).  Verify it is positive.
        assertTrue("Default clientQueueSize should be > 0", appender.clientQueueSize > 0);

        // Change the queue size and verify the field is updated.
        int newSize = 512;
        appender.setClientQueueSize(newSize);
        assertEquals("clientQueueSize should be updated by setClientQueueSize", newSize, appender.clientQueueSize);
    }
}
