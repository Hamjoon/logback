package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.ServerSocket;

/**
 * Test that verifies the {@code setPort(int)} / {@code getPort()} contract of
 * {@link AbstractServerSocketAppender}.  The abstract class requires a few
 * additional abstract methods to be implemented; they are provided as simple
 * stubs because the test only exercises the port handling logic.
 */
public class AbstractServerSocketAppender_setPort_9_STest {

    /** Minimal concrete subclass of the abstract class so we can instantiate it. */
    private static class TestServerSocketAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – we are only interested in the port handling.
        }

        @Override
        protected void startServer() {
            // No‑op – not needed for this test.
        }

        @Override
        protected void stopServer() {
            // No‑op – not needed for this test.
        }

        /**
         * Stub implementation for the abstract {@code getPST()} method.
         * The real implementation returns a {@link ServerSocket} used by the
         * appender; returning {@code null} is sufficient for this unit test.
         */
        @Override
        protected ServerSocket getPST() {
            return null;
        }
    }

    @Test
    public void testSetPort() {
        TestServerSocketAppender appender = new TestServerSocketAppender();

        // The default port defined in AbstractServerSocketAppender is 0.
        assertEquals(0, appender.getPort());

        int newPort = 12345;
        appender.setPort(newPort);

        // After calling setPort, getPort should return the value we set.
        assertEquals(newPort, appender.getPort());
    }
}
