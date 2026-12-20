package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import java.net.ServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getPort_8_STest {

    // Minimal concrete implementation of the abstract class for testing purposes
    private static class TestServerSocketAppender extends AbstractServerSocketAppender<Object> {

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

        // The abstract method that the original test missed.
        // In the current Logback version this method returns a ServerSocket.
        @Override
        protected ServerSocket getPST() {
            // Return null because the test does not need a real server socket.
            return null;
        }
    }

    @Test
    public void testGetPort() {
        TestServerSocketAppender appender = new TestServerSocketAppender();

        // Verify the default port (should be 0 as per Logback's default)
        assertEquals(0, appender.getPort());

        // Set a custom port and verify that getPort returns the same value
        int expectedPort = 12345;
        appender.setPort(expectedPort);
        assertEquals(expectedPort, appender.getPort());
    }
}
