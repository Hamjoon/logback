package ch.qos.logback.core.net;

import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.encoder.PatternLayoutEncoderBase;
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
        public String getRemoteHost() {
            return null;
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

        // In newer Logback versions AbstractSocketAppender also declares an abstract
        // getPST() method.  The concrete implementation can simply return null for
        // the purposes of this test.
        @Override
        public PatternLayoutEncoderBase<Object> getPST() {
            return null;
        }
    }

    @Test
    public void testGetEventDelayLimit() {
        // Create the concrete appender.
        TestAppender appender = new TestAppender();

        // 1. Verify the default value (the implementation in Logback defaults to
        //    Duration.ZERO which is equivalent to a Duration of 0 ms).
        Duration defaultDelay = appender.getEventDelayLimit();
        assertNotNull("Default eventDelayLimit should not be null", defaultDelay);
        assertEquals("Default eventDelayLimit should be zero milliseconds",
                new Duration(0L), defaultDelay);

        // 2. Set a custom delay and verify that the getter returns the same instance.
        Duration customDelay = new Duration(1234L);
        appender.setEventDelayLimit(customDelay);
        assertSame("Getter should return the exact Duration instance set via setter",
                customDelay, appender.getEventDelayLimit());
    }
}
