package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit test for {@link AbstractSocketAppender#setPort(int)}.
 */
public class AbstractSocketAppender_setPort_9_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} to expose the
     * protected {@code port} field for verification.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        public void start() {
            // No‑op for this test
        }

        @Override
        public void stop() {
            // No‑op for this test
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op for this test
        }

        /** Expose the current port value for assertions. */
        int getPortValue() {
            return this.port;
        }
    }

    @Test
    public void testSetPort() {
        TestSocketAppender appender = new TestSocketAppender();

        // Verify default port (should be 0 as per Logback's default)
        assertEquals(0, appender.getPortValue());

        // Set a valid positive port and verify the internal state is updated.
        int expectedPort = 12345;
        appender.setPort(expectedPort);
        assertEquals("Port should be updated to the value passed to setPort()", expectedPort,
                appender.getPortValue());

        // Setting another valid port should overwrite the previous value.
        int anotherPort = 54321;
        appender.setPort(anotherPort);
        assertEquals("Port should reflect the most recent setPort() call", anotherPort,
                appender.getPortValue());
    }
}
