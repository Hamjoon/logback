package ch.qos.logback.core.net;

import java.io.OutputStream;
import java.io.ByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getPort_10_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for testing the {@code getPort()} method.
     */
    private static class DummyAppender extends AbstractSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we are not testing actual logging behaviour.
        }

        @Override
        protected OutputStream getOutputStream() {
            // Return a harmless stream; the socket logic is never exercised in this test.
            return new ByteArrayOutputStream();
        }
    }

    @Test
    public void testGetPort() {
        DummyAppender appender = new DummyAppender();

        // By default the port should be 0 (the default value in AbstractSocketAppender).
        assertEquals("Default port should be 0", 0, appender.getPort());

        // Set a specific port and verify that getPort returns the same value.
        int expectedPort = 8080;
        appender.setPort(expectedPort);
        assertEquals("Port after setPort should match the value provided", expectedPort, appender.getPort());
    }
}
