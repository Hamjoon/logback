package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.net.ServerSocket;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getPort_8_SBTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * that satisfies all abstract method contracts. The implementation of
     * {@code getPST()} simply returns {@code null} because the test does not
     * depend on its behaviour.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void startServer() {
            // No‑op for test purposes
        }

        @Override
        protected void stopServer() {
            // No‑op for test purposes
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op for test purposes
        }

        @Override
        protected ServerSocket getPST() {
            // The real implementation returns the underlying ServerSocket.
            // For this unit test we can safely return null.
            return null;
        }
    }

    @Test
    public void testGetPort() {
        // Create an instance of the concrete test appender.
        AbstractServerSocketAppender<Object> appender = new TestAppender();

        // Use the public setter to assign a port value.
        int expectedPort = 12345;
        appender.setPort(expectedPort);

        // Verify that getPort() returns the value that was set.
        assertEquals(
                "The port returned by getPort() should match the value set via setPort()",
                expectedPort,
                appender.getPort()
        );
    }
}
