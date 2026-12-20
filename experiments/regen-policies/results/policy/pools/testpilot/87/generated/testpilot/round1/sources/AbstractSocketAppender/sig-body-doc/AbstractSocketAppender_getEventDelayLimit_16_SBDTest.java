package ch.qos.logback.core.net;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getEventDelayLimit_16_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} so that we can
     * instantiate it and exercise {@code getEventDelayLimit()}.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        // ----------------------------------------------------------------------
        // AbstractSocketAppender requires a few abstract methods.  For the purpose
        // of this test they can return dummy values.
        // ----------------------------------------------------------------------
        @Override
        protected String getRemoteHost() {
            return null;
        }

        @Override
        protected int getPort() {
            return 0;
        }

        @Override
        protected java.net.InetAddress getRemoteAddress() {
            return null;
        }

        @Override
        protected int getRemotePort() {
            return 0;
        }

        @Override
        protected java.net.SocketAddress getRemoteSocketAddress() {
            return null;
        }

        @Override
        protected String getRemoteSocketAddressString() {
            return null;
        }
    }

    @Test
    public void testGetEventDelayLimit() {
        // Create the concrete appender.
        TestAppender appender = new TestAppender();

        // 1. Verify the default value (the implementation in Logback defaults to
        //    Duration.ZERO).
        Duration defaultDelay = appender.getEventDelayLimit();
        assertNotNull("Default eventDelayLimit should not be null", defaultDelay);
        assertEquals("Default eventDelayLimit should be Duration.ZERO",
                Duration.ZERO, defaultDelay);

        // 2. Set a custom delay and verify that the getter returns the same instance.
        Duration customDelay = Duration.buildByMillis(1234);
        appender.setEventDelayLimit(customDelay);
        assertSame("Getter should return the exact Duration instance set via setter",
                customDelay, appender.getEventDelayLimit());
    }
}
