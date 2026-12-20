package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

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
            protected void append(Object eventObject) {
                // no‑op for test
            }
        };

        // Use the public setter to assign a port value.
        int expectedPort = 12345;
        appender.setPort(expectedPort);

        // Verify that getPort() returns the value that was set.
        assertEquals("The port returned by getPort() should match the value set via setPort()", 
                     expectedPort, appender.getPort());
    }
}
