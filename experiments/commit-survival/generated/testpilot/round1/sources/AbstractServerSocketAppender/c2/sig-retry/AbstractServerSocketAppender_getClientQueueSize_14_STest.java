package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getClientQueueSize_14_STest {

    @Test
    public void testGetClientQueueSize() {
        // Create a minimal concrete subclass of the abstract class.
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

            @Override
            protected PatternLayoutEncoder getPST() {
                // no‑op for test, encoder is not needed for this unit test
                return null;
            }
        };

        // Capture the default queue size (implementation‑defined, but we only need it for a relative change)
        int defaultSize = appender.getClientQueueSize();

        // Change the queue size via the public setter and verify the getter reflects the change.
        int newSize = defaultSize + 123; // arbitrary different value
        appender.setClientQueueSize(newSize);
        assertEquals("getClientQueueSize should return the value set via setClientQueueSize",
                     newSize, appender.getClientQueueSize());
    }
}
