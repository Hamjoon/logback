package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AbstractSocketAppender_setReconnectionDelay_11_SBTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} so that we can
     * instantiate it and exercise {@code setReconnectionDelay(Duration)}.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // no‑op
        }

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        /**
         * The abstract {@code getPST()} method introduced in newer Logback versions.
         * For the purpose of this test it can simply return {@code null}.
         */
        @Override
        public String getPST() {
            return null;
        }
    }

    @Test
    public void testSetReconnectionDelay() throws Exception {
        TestSocketAppender appender = new TestSocketAppender();

        // 1. Set a non‑null reconnection delay and verify the internal field is updated.
        Duration fiveSeconds = Duration.buildBySeconds(5);
        appender.setReconnectionDelay(fiveSeconds);

        Field field = AbstractSocketAppender.class.getDeclaredField("reconnectionDelay");
        field.setAccessible(true);
        Object stored = field.get(appender);
        assertEquals("Reconnection delay should be stored correctly", fiveSeconds, stored);

        // 2. Set the delay to null and verify the field becomes null.
        appender.setReconnectionDelay(null);
        assertNull("Reconnection delay should be null after setting null", field.get(appender));
    }
}
