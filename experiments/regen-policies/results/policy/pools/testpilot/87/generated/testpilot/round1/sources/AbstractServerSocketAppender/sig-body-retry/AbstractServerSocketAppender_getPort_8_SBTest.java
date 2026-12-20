package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;

// JUnit 4 test for AbstractServerSocketAppender#getPort()
public class AbstractServerSocketAppender_getPort_8_SBTest {

    @Test
    public void testGetPort() {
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
            protected void buildServerSocket() {
                // no‑op for test
            }

            @Override
            protected void append(Object eventObject) {
                // no‑op for test
            }

            // AbstractServerSocketAppender also declares an abstract getPST() method.
            // For the purpose of this test we can simply return null.
            @Override
            protected ProtocolServerThread getPST() {
                return null;
            }
        };

        int expectedPort = 54321;

        // Use the public setter to assign the port.
        appender.setPort(expectedPort);

        // Verify that getPort() returns the value we set.
        assertEquals("getPort() should return the port that was set via setPort()", expectedPort,
                appender.getPort());
    }
}
