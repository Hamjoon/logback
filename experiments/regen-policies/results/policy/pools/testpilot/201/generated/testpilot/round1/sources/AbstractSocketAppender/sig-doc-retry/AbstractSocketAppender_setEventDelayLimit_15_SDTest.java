package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.InetAddress;

import static org.junit.Assert.*;

public class AbstractSocketAppender_setEventDelayLimit_15_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} so that we can
     * instantiate it and exercise {@code setEventDelayLimit(Duration)}.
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
        public InetAddress getRemoteAddress() {
            return null;
        }

        /**
         * The original {@code AbstractSocketAppender} defines an abstract {@code getPST()}
         * method (used internally for protocol‑specific handling).  For the purpose of this
         * test we can return {@code null} because the method is never invoked.
         */
        @Override
        protected String getPST() {
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op for testing
        }

        @Override
        protected void postProcess(Object eventObject) {
            // no‑op for testing
        }

        @Override
        public void start() {
            // no‑op for testing
        }

        @Override
        public void stop() {
            // no‑op for testing
        }
    }

    @Test
    public void testSetEventDelayLimit() throws Exception {
        // Arrange: create the appender and a positive duration (500 ms)
        TestSocketAppender appender = new TestSocketAppender();
        Duration expected = new Duration(500L);   // 500 ms

        // Act: set the event delay limit
        appender.setEventDelayLimit(expected);

        // Assert: the private field 'eventDelayLimit' must now hold the same Duration instance
        Field field = AbstractSocketAppender.class.getDeclaredField("eventDelayLimit");
        field.setAccessible(true);
        Duration actual = (Duration) field.get(appender);
        assertEquals("The eventDelayLimit field should be updated with the supplied Duration",
                expected, actual);
    }
}
