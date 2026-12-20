package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;   // the return type of getPST()
import org.junit.Test;

import static org.junit.Assert.*;

public class AbstractSocketAppender_getReconnectionDelay_12_SBDTest {

    @Test
    public void testGetReconnectionDelay() {
        // Arrange: create a concrete instance of the abstract class
        TestSocketAppender appender = new TestSocketAppender();

        // Act: set a specific reconnection delay and retrieve it
        Duration expected = new Duration(1234L); // 1.234 seconds
        appender.setReconnectionDelay(expected);
        Duration actual = appender.getReconnectionDelay();

        // Assert: the returned value must be the same instance that was set
        assertSame("The reconnection delay returned should be the same instance that was set",
                expected, actual);
    }

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for testing the protected {@code setReconnectionDelay} /
     * {@code getReconnectionDelay} methods.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: not needed for this test
        }

        @Override
        public String getRemoteHost() {
            return null; // not used in this test
        }

        @Override
        public int getPort() {
            return 0; // not used in this test
        }

        // The method is not abstract in the current version of AbstractSocketAppender,
        // therefore we do not annotate it with @Override.
        public java.net.InetAddress getRemoteAddress() {
            return null; // not used in this test
        }

        @Override
        public void start() {
            // No‑op: not needed for this test
        }

        @Override
        public void stop() {
            // No‑op: not needed for this test
        }

        /**
         * AbstractSocketAppender defines an abstract {@code getPST()} method.
         * The concrete return type in the library is {@link PatternLayoutEncoder},
         * so we implement it accordingly.
         */
        @Override
        public PatternLayoutEncoder getPST() {
            return null; // not needed for this test
        }
    }
}
