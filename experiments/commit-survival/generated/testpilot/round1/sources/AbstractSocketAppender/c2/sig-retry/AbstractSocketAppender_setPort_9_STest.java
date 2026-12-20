package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_setPort_9_STest {

    /**
     * A minimal concrete implementation of {@link AbstractSocketAppender}
     * required for testing the protected {@code setPort} method.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: we only need the class to be instantiable.
        }

        /**
         * {@link AbstractSocketAppender} declares this abstract method.
         * For the purpose of this test a {@code null} encoder is sufficient.
         */
        @Override
        protected PatternLayoutEncoder getPST() {
            return null;
        }
    }

    @Test
    public void testSetPort() {
        TestSocketAppender appender = new TestSocketAppender();

        // ----- valid port -------------------------------------------------
        int validPort = 12345;
        appender.setPort(validPort);
        // AbstractSocketAppender provides a public getter for the port.
        assertEquals("Port should be set to the value supplied", validPort, appender.getPort());

        // ----- invalid port (negative) ------------------------------------
        try {
            appender.setPort(-1);
            fail("Expected IllegalArgumentException for negative port");
        } catch (IllegalArgumentException e) {
            // expected – verify the message mentions the invalid value
            assertTrue(e.getMessage().contains("-1"));
        }

        // ----- invalid port (greater than 65535) ---------------------------
        try {
            appender.setPort(70000);
            fail("Expected IllegalArgumentException for port > 65535");
        } catch (IllegalArgumentException e) {
            // expected – verify the message mentions the invalid value
            assertTrue(e.getMessage().contains("70000"));
        }
    }
}
