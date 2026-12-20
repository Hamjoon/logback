package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_setPort_9_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * required for instantiating the abstract class.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {
        // The abstract class expects a concrete type for the generic parameter.
        // No additional behaviour is needed for this test.
        @Override
        protected void startServer() {
            // no‑op
        }

        @Override
        protected void stopServer() {
            // no‑op
        }
    }

    @Test
    public void testSetPort() {
        TestAppender appender = new TestAppender();

        // Choose an arbitrary, valid port number.
        int expectedPort = 12345;
        appender.setPort(expectedPort);

        // Verify that the port was stored correctly.
        // AbstractServerSocketAppender provides a public getter.
        assertEquals("Port should be set to the value passed to setPort()", expectedPort, appender.getPort());
    }
}
