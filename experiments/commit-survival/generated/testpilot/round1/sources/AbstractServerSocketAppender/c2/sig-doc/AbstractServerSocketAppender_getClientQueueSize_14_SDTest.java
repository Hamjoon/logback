package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.server.AbstractServerSocketAppender;
import ch.qos.logback.core.net.server.RemoteAppenderEventHandler;
import org.junit.Test;

import static org.junit.Assert.*;

import java.net.Socket;

/**
 * Test for {@link AbstractServerSocketAppender#getClientQueueSize()}.
 */
public class AbstractServerSocketAppender_getClientQueueSize_14_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * required to instantiate the abstract class.
     */
    private static class DummyAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected RemoteAppenderEventHandler<Object> createEventHandler(Socket socket) {
            // No real event handling needed for this test.
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // No-op – not used in this test.
        }
    }

    @Test
    public void testGetClientQueueSize() {
        DummyAppender appender = new DummyAppender();

        // Verify the default value is a positive integer (Logback defaults to 256).
        int defaultSize = appender.getClientQueueSize();
        assertTrue("Default client queue size should be positive", defaultSize > 0);

        // Change the queue size and verify the getter reflects the new value.
        int newSize = 1234;
        appender.setClientQueueSize(newSize);
        assertEquals("Getter should return the value set via setter", newSize, appender.getClientQueueSize());
    }
}
