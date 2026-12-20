package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import javax.net.ServerSocketFactory;

/**
 * Tests for {@link AbstractServerSocketAppender#getClientQueueSize()}.
 */
public class AbstractServerSocketAppender_getClientQueueSize_14_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * that allows us to instantiate the class without starting any real server.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected ServerSocketFactory getServerSocketFactory() {
            // No real server socket is needed for this test.
            return null;
        }

        @Override
        protected void startServer() {
            // No‑op – we never start a server in this unit test.
        }

        @Override
        protected void stopServer() {
            // No‑op – we never stop a server in this unit test.
        }

        @Override
        protected void append(Object eventObject) {
            // Not used in this test.
        }

        /**
         * The abstract {@code getPST()} method (returning the internal
         * {@link ServerThread}) must be implemented even though it is not
         * used in this test.
         */
        @Override
        protected AbstractServerSocketAppender.ServerThread getPST() {
            return null;
        }
    }

    @Test
    public void testGetClientQueueSize() {
        TestAppender appender = new TestAppender();

        // Verify the default queue size defined in AbstractServerSocketAppender (256).
        assertEquals("Default client queue size should be 256", 256, appender.getClientQueueSize());

        // Change the queue size via the public setter and verify the getter reflects the change.
        int newSize = 512;
        appender.setClientQueueSize(newSize);
        assertEquals("Client queue size should reflect the value set via setClientQueueSize",
                newSize, appender.getClientQueueSize());
    }
}
