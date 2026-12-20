package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getPort_8_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * required for testing the {@code getPort()} method.
     */
    private static class TestServerSocketAppender extends AbstractServerSocketAppender<Object> {

        // AbstractServerSocketAppender requires a concrete implementation of startServer()
        // and stopServer(). For the purpose of this test they can be no‑ops.
        @Override
        protected void startServer() {
            // no‑op
        }

        @Override
        protected void stopServer() {
            // no‑op
        }

        // AbstractAppender requires an implementation of the append method.
        @Override
        protected void append(Object eventObject) {
            // no‑op – not needed for this test
        }
    }

    @Test
    public void testGetPort() {
        TestServerSocketAppender appender = new TestServerSocketAppender();

        // Set a known port value using the public setter (inherited from AbstractServerSocketAppender)
        int expectedPort = 12345;
        appender.setPort(expectedPort);

        // Verify that getPort() returns the value that was set
        assertEquals("The port returned by getPort() should match the value set via setPort()", 
                     expectedPort, appender.getPort());
    }
}
