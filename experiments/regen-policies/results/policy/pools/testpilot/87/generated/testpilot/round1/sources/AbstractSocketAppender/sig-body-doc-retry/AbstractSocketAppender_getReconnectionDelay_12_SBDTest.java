package ch.qos.logback.core.net;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Fixed test for {@link AbstractSocketAppender#getReconnectionDelay()}.
 */
public class AbstractSocketAppender_getReconnectionDelay_12_SBDTest {

    /**
     * Concrete subclass of {@link AbstractSocketAppender} used for testing.
     */
    private static class DummyAppender extends AbstractSocketAppender<Object> {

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
         * The abstract {@code getPST()} method from {@link AbstractSocketAppender}
         * is not needed for this test, so we simply return {@code null}.
         */
        @Override
        protected Protocol getPST() {
            return null;
        }
    }

    @Test
    public void testGetReconnectionDelay() {
        // Create an instance and set a known reconnection delay
        DummyAppender appender = new DummyAppender();
        Duration expected = new Duration(1234L); // 1234 ms
        appender.setReconnectionDelay(expected);

        // Verify that the getter returns exactly the value that was set
        Duration actual = appender.getReconnectionDelay();
        assertSame(
                "getReconnectionDelay should return the same Duration instance set via setter",
                expected,
                actual);

        // Also verify the default value is non‑null when the property is not explicitly set
        DummyAppender defaultAppender = new DummyAppender();
        Duration defaultDelay = defaultAppender.getReconnectionDelay();
        assertNotNull("Default reconnectionDelay should not be null", defaultDelay);
    }
}
