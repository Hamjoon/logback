package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getPort_10_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} so that we can
     * instantiate it and exercise the {@code getPort()} / {@code setPort(int)} methods.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: this test does not need to actually send anything.
        }

        /**
         * {@link AbstractSocketAppender} declares this method as abstract.
         * The concrete implementation is irrelevant for the current test, so we
         * simply return a dummy value.
         */
        @Override
        protected String getPST() {
            return "dummy-protocol";
        }
    }

    @Test
    public void testGetPort() {
        TestAppender appender = new TestAppender();

        // Verify the default value (logback defines it as 0)
        assertEquals("Default port should be 0", 0, appender.getPort());

        // Change the port and verify that the getter returns the new value
        int newPort = 12345;
        appender.setPort(newPort);
        assertEquals("Port after setPort should be returned by getPort", newPort, appender.getPort());
    }
}
