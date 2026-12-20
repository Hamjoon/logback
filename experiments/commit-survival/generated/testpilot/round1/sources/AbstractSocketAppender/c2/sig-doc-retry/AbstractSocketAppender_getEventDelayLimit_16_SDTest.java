package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.encoder.PatternLayoutEncoder;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import static org.junit.Assert.*;

public class AbstractSocketAppender_getEventDelayLimit_16_SDTest {

    // Minimal concrete implementation of the abstract class for testing purposes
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
        protected void append(Object eventObject) {
            // No‑op for test
        }

        // Abstract method introduced in newer versions of Logback.
        // For the purpose of this test we can safely return null because the
        // test does not depend on the encoder.
        @Override
        public PatternLayoutEncoder getPST() {
            return null;
        }
    }

    @Test
    public void testGetEventDelayLimit() {
        TestSocketAppender appender = new TestSocketAppender();

        // Define a specific Duration and set it
        Duration expected = Duration.buildByMilliseconds(1234);
        appender.setEventDelayLimit(expected);

        // Verify that the getter returns the same instance/value
        Duration actual = appender.getEventDelayLimit();
        assertSame("The returned Duration should be the same instance set via the setter", expected, actual);
        assertEquals("The returned Duration should have the expected length",
                expected.getMilliseconds(), actual.getMilliseconds());
    }
}
