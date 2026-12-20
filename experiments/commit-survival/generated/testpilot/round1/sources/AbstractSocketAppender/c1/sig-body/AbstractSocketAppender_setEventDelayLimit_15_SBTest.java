package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AbstractSocketAppender_setEventDelayLimit_15_SBTest {

    /**
     * A minimal concrete implementation of {@link AbstractSocketAppender} so that we can
     * instantiate it and invoke {@code setEventDelayLimit}. All abstract methods are
     * stubbed with harmless dummy values.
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
        protected void append(Object eventObject) {
            // no‑op for testing
        }
    }

    @Test
    public void testSetEventDelayLimit() throws Exception {
        // Arrange: create the appender and a non‑zero Duration
        DummySocketAppender appender = new DummySocketAppender();
        Duration expected = Duration.buildByMilliseconds(1234L);

        // Act: set the eventDelayLimit
        appender.setEventDelayLimit(expected);

        // Assert: the protected field 'eventDelayLimit' now holds the same instance
        Field field = AbstractSocketAppender.class.getDeclaredField("eventDelayLimit");
        field.setAccessible(true);
        Object actual = field.get(appender);
        assertSame("eventDelayLimit should be the exact instance passed to the setter", expected, actual);
    }
}
