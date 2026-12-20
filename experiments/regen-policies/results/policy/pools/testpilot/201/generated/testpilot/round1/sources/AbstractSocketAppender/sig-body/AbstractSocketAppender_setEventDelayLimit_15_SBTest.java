package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AbstractSocketAppender_setEventDelayLimit_15_SBTest {

    /**
     * Concrete subclass of {@link AbstractSocketAppender} that provides the minimal
     * implementations required for instantiation.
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
        protected void append(Object eventObject) {
            // no‑op for testing
        }
    }

    @Test
    public void testSetEventDelayLimit() throws Exception {
        TestSocketAppender appender = new TestSocketAppender();

        // Obtain the private field that stores the delay limit.
        Field delayField = AbstractSocketAppender.class.getDeclaredField("eventDelayLimit");
        delayField.setAccessible(true);

        // 1. Set a non‑null Duration and verify the field is updated.
        Duration expected = new Duration(1234L); // 1234 milliseconds
        appender.setEventDelayLimit(expected);
        Duration actual = (Duration) delayField.get(appender);
        assertEquals("The eventDelayLimit field should contain the Duration set via the setter",
                expected, actual);

        // 2. Set null and verify the field becomes null.
        appender.setEventDelayLimit(null);
        assertNull("The eventDelayLimit field should be null after setting null",
                delayField.get(appender));
    }
}
