package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_setPort_9_STest {

    // Minimal concrete subclass of the abstract class so we can instantiate it.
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
