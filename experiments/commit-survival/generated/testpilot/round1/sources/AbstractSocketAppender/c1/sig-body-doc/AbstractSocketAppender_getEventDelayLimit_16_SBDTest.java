package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AbstractSocketAppender_getEventDelayLimit_16_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} so that we can
     * instantiate it and exercise {@code getEventDelayLimit()}.
     */
    private static class DummySocketAppender extends AbstractSocketAppender<Object> {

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

        @Override
        public void start() {
            // no‑op for test
        }

        @Override
        public void stop() {
            // no‑op for test
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op for test
        }
    }

    @Test
    public void testGetEventDelayLimit() throws Exception {
        DummySocketAppender appender = new DummySocketAppender();

        // The default value should be non‑null (Logback initialises it to Duration.ZERO)
        Duration defaultDelay = appender.getEventDelayLimit();
        assertNotNull("Default eventDelayLimit must not be null", defaultDelay);

        // Create a custom Duration and inject it via reflection (the field is private)
        Duration customDelay = Duration.buildDuration("10 seconds");
        Field field = AbstractSocketAppender.class.getDeclaredField("eventDelayLimit");
        field.setAccessible(true);
        field.set(appender, customDelay);

        // Verify that the getter returns the value we set
        Duration retrieved = appender.getEventDelayLimit();
        assertSame("Getter should return the exact instance set via reflection", customDelay, retrieved);
        assertEquals("Getter should return a Duration equal to the one set", customDelay, retrieved);
    }
}
