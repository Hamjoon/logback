package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.server.ProtocolServerTransport;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.net.ServerSocket;

/**
 * Test for {@link AbstractServerSocketAppender#setPort(int)}.
 */
public class AbstractServerSocketAppender_setPort_9_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * required for testing the {@code setPort} method.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected ServerSocket createServerSocket() throws IOException {
            // No real server socket is needed for this test.
            return null;
        }

        // Abstract method introduced in newer Logback versions.
        @Override
        protected ProtocolServerTransport getPST() {
            // Not needed for the setPort test – return a dummy value.
            return null;
        }

        @Override
        public void start() {
            // No‑op for the test.
        }

        @Override
        public void stop() {
            // No‑op for the test.
        }
    }

    @Test
    public void testSetPort() {
        TestAppender appender = new TestAppender();

        // Verify default port (should be 0 as per AbstractServerSocketAppender definition)
        assertEquals("Default port should be 0 before setting", 0, appender.getPort());

        // Set a specific port and verify that the getter reflects the change.
        int expectedPort = 12345;
        appender.setPort(expectedPort);
        assertEquals("Port should be updated by setPort()", expectedPort, appender.getPort());

        // Change to another value to ensure mutability.
        int anotherPort = 54321;
        appender.setPort(anotherPort);
        assertEquals("Port should reflect the most recent setPort() call", anotherPort, appender.getPort());
    }
}
