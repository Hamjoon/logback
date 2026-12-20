package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import static org.junit.Assert.*;

public class AbstractSocketAppender_getEventDelayLimit_16_SBDTest {

    /**
     * Concrete subclass of {@link AbstractSocketAppender} that provides
     * no‑op implementations for the abstract members. This allows us to
     * instantiate the class and exercise the {@code getEventDelayLimit}
     * accessor without needing a real network connection.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        public java.net.InetAddress getRemoteAddress() {
            return null;
        }

        @Override
        public int getRemotePort() {
            return 0;
        }

        @Override
        public java.net.SocketAddress getRemoteSocketAddress() {
            return null;
        }

        @Override
        public String getRemoteSocketAddressString() {
            return null;
        }

        /**
         * The {@code AbstractSocketAppender} defines an abstract {@code getPST()}
         * method (Post‑processor). For the purpose of this test we can simply
         * return {@code null} because the post‑processor is not used.
         */
        @Override
        protected PostProcessor getPST() {
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op: we are not testing the actual appending logic.
        }
    }

    @Test
    public void testGetEventDelayLimit() {
        TestSocketAppender appender = new TestSocketAppender();

        // Verify the default value is non‑null (Logback defaults to Duration.ZERO)
        Duration defaultDelay = appender.getEventDelayLimit();
        assertNotNull("Default eventDelayLimit should not be null", defaultDelay);

        // Set a custom delay and verify the getter returns the exact instance/value
        Duration customDelay = Duration.valueOf("5 seconds");
        appender.setEventDelayLimit(customDelay);

        Duration retrievedDelay = appender.getEventDelayLimit();
        assertSame("Getter should return the same Duration instance that was set",
                customDelay, retrievedDelay);
        assertEquals("Getter should return a Duration equal to the one set",
                customDelay, retrievedDelay);
    }
}
