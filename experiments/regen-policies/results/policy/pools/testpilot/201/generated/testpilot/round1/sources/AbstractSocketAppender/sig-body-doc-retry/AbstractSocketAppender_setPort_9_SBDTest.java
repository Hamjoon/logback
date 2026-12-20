package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.encoder.PatternLayoutEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_setPort_9_SBDTest {

    /**
     * Concrete implementation of {@link AbstractSocketAppender} used only for testing
     * the {@code setPort(int)} method.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: we are not testing the actual logging behaviour.
        }

        @Override
        protected PatternLayoutEncoder getPST() {
            // This method is not needed for the setPort test; returning null is sufficient.
            return null;
        }
    }

    @Test
    public void testSetPort() {
        TestSocketAppender appender = new TestSocketAppender();

        // A set of representative port values, including edge cases.
        int[] testPorts = {0, 1, 8080, -1, Integer.MAX_VALUE};

        for (int port : testPorts) {
            appender.setPort(port);
            // Verify that the internal state reflects the value supplied to setPort().
            assertEquals("Port should be set to the value passed to setPort()", port, appender.getPort());
        }
    }
}
