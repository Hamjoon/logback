package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.io.OutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AbstractSocketAppender_setReconnectionDelay_11_STest {

    // Minimal concrete subclass of AbstractSocketAppender to allow instantiation.
    private static class TestAppender extends AbstractSocketAppender<Object> {
        @Override
        protected OutputStream getOutputStream() {
            // No actual socket is used in this test.
            return null;
        }

        @Override
        public void start() {
            // No-op for testing.
        }

        @Override
        public void stop() {
            // No-op for testing.
        }
    }

    @Test
    public void testSetReconnectionDelay() throws Exception {
        TestAppender appender = new TestAppender();

        // Create a Duration of 5 seconds.
        Duration fiveSeconds = Duration.buildDuration("5 seconds");

        // Invoke the method under test.
        appender.setReconnectionDelay(fiveSeconds);

        // Verify that the private field 'reconnectionDelay' was updated.
        Field reconDelayField = AbstractSocketAppender.class.getDeclaredField("reconnectionDelay");
        reconDelayField.setAccessible(true);
        Duration storedDelay = (Duration) reconDelayField.get(appender);
        assertEquals("reconnectionDelay field should match the supplied Duration", fiveSeconds, storedDelay);

        // Verify that the derived field 'reconnectionDelayMs' reflects the same value in milliseconds.
        Field reconDelayMsField = AbstractSocketAppender.class.getDeclaredField("reconnectionDelayMs");
        reconDelayMsField.setAccessible(true);
        long storedMs = (Long) reconDelayMsField.get(appender);
        assertEquals("reconnectionDelayMs should be 5000 ms for a 5‑second Duration", 5000L, storedMs);
    }
}
