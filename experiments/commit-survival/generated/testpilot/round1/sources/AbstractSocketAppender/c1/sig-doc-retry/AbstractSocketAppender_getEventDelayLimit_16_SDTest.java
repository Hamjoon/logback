package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import static org.junit.Assert.*;

public class AbstractSocketAppender_getEventDelayLimit_16_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for exercising the {@code getEventDelayLimit()} method.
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
        protected void append(Object eventObject) {
            // No‑op for testing
        }

        @Override
        public void start() {
            // No‑op for testing
        }

        @Override
        public void stop() {
            // No‑op for testing
        }

        /**
         * The abstract {@code getPST()} method (PST = Protocol) must be
         * implemented.  For the purpose of this test any concrete protocol
         * works; we simply return {@link Protocol#TCP}.
         */
        @Override
        protected Protocol getPST() {
            return Protocol.TCP;
        }
    }

    @Test
    public void testGetEventDelayLimit() {
        // Verify default value is non‑null (Logback defines it as 0 ms)
        TestSocketAppender defaultAppender = new TestSocketAppender();
        Duration defaultDelay = defaultAppender.getEventDelayLimit();
        assertNotNull("Default eventDelayLimit should not be null", defaultDelay);
        assertEquals("Default eventDelayLimit should be zero milliseconds",
                Duration.buildByMilliseconds(0), defaultDelay);

        // Set a custom Duration and verify the getter returns the same instance
        TestSocketAppender appender = new TestSocketAppender();
        Duration customDelay = Duration.buildByMilliseconds(1234);
        appender.setEventDelayLimit(customDelay);
        assertSame("Getter should return the exact Duration instance set via setter",
                customDelay, appender.getEventDelayLimit());
    }
}
