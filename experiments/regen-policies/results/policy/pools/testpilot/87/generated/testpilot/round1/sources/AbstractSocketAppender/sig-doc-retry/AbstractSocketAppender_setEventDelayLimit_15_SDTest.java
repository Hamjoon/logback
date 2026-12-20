package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class AbstractSocketAppender_setEventDelayLimit_15_SDTest {

    /**
     * Verifies that {@link AbstractSocketAppender#setEventDelayLimit(Duration)} stores a
     * non‑negative duration and rejects a negative one.
     */
    @Test
    public void testSetEventDelayLimit() throws Exception {
        // --------------------------------------------------------------------
        // 1. Positive duration – the field must be set to the supplied instance.
        // --------------------------------------------------------------------
        TestAppender appender = new TestAppender();

        // Duration.valueOf parses strings like "100ms"
        Duration positive = Duration.valueOf("100ms");
        appender.setEventDelayLimit(positive);

        Field field = AbstractSocketAppender.class.getDeclaredField("eventDelayLimit");
        field.setAccessible(true);
        Duration stored = (Duration) field.get(appender);
        assertSame("The stored duration should be the same instance that was set", positive, stored);

        // --------------------------------------------------------------------
        // 2. Negative duration – the method must throw IllegalArgumentException.
        // --------------------------------------------------------------------
        Duration negative = new Duration(-1, TimeUnit.MILLISECONDS);
        try {
            appender.setEventDelayLimit(negative);
            fail("Expected IllegalArgumentException when a negative Duration is supplied");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for instantiation in the test.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        public int getQueueSize() {
            return 1;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for this test.
        }

        /**
         * The abstract {@code getPST()} method is not used by this test,
         * so a simple stub returning {@code null} is sufficient.
         */
        @Override
        public PatternLayoutEncoder getPST() {
            return null;
        }
    }
}
