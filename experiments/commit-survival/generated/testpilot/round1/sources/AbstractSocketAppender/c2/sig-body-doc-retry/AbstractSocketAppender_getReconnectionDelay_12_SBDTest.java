package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getReconnectionDelay_12_SBDTest {

    /**
     * Concrete subclass of {@link AbstractSocketAppender} used only for testing.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op for test
        }

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        /**
         * The abstract {@code getPST()} method is used only for logging purposes
         * inside {@link AbstractSocketAppender}.  For the test we can return any
         * non‑null string.
         */
        @Override
        protected String getPST() {
            return "test";
        }

        @Override
        public void start() {
            // invoke the parent implementation to keep lifecycle consistent
            super.start();
        }

        @Override
        public void stop() {
            super.stop();
        }
    }

    @Test
    public void testGetReconnectionDelay() {
        // Arrange: create appender and set a known reconnection delay
        TestSocketAppender appender = new TestSocketAppender();
        Duration expected = Duration.buildByMilliseconds(1234);
        appender.setReconnectionDelay(expected);

        // Act: retrieve the reconnection delay via the getter
        Duration actual = appender.getReconnectionDelay();

        // Assert: the getter returns the exact value that was set
        assertEquals("Reconnection delay should match the value set via setter", expected, actual);
    }
}
