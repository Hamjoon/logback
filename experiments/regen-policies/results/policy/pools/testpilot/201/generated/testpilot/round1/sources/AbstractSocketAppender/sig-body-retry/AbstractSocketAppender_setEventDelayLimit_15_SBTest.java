package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.InetAddress;

import static org.junit.Assert.*;

public class AbstractSocketAppender_setEventDelayLimit_15_SBTest {

    /**
     * Concrete subclass of {@link AbstractSocketAppender} that provides the minimal
     * implementations required for instantiation.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected String getRemoteHost() {
            return "localhost";
        }

        @Override
        protected int getPort() {
            return 0;
        }

        @Override
        protected InetAddress getRemoteAddress() {
            return null;
        }

        @Override
        protected int getRemotePort() {
            return 0;
        }

        /**
         * The abstract {@code getPST()} method (PST = Protocol) must be implemented.
         * For the purpose of this test any protocol works; we simply return TCP.
         */
        @Override
        protected Protocol getPST() {
            return Protocol.TCP;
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
