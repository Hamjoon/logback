package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getPort_10_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for instantiation in the test.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: we only need the object to exist for the test.
        }

        /**
         * {@link AbstractSocketAppender} declares an additional abstract
         * method {@code getPST()} that must be implemented.  The concrete
         * behaviour is irrelevant for this test, so we simply return {@code null}.
         */
        @Override
        protected String getPST() {
            return null;
        }
    }

    @Test
    public void testGetPort() {
        TestSocketAppender appender = new TestSocketAppender();

        // Verify the default port value (as defined by the class – typically 0)
        assertEquals("Default port should be 0", 0, appender.getPort());

        // Set a specific port and verify that getPort returns the same value
        int expectedPort = 8080;
        appender.setPort(expectedPort);
        assertEquals("Port should match the value set via setPort()", expectedPort, appender.getPort());
    }
}
