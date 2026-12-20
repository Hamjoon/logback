package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PostProcessor;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class AbstractSocketAppender_setReconnectionDelay_11_STest {

    /**
     * Minimal concrete subclass of {@link AbstractSocketAppender} that satisfies all
     * abstract members required for the test. No real networking is performed.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        @Override
        protected OutputStream getOutputStream() {
            // No socket is opened for this unit test.
            return null;
        }

        @Override
        protected PostProcessor<Object> getPST() {
            // The post‑processor is not needed for this test.
            return null;
        }

        @Override
        public void start() {
            // No‑op – we only need the object to be instantiated.
        }

        @Override
        public void stop() {
            // No‑op.
        }
    }

    @Test
    public void testSetReconnectionDelay() throws Exception {
        TestAppender appender = new TestAppender();

        // Build a Duration of 5 seconds.  The Duration class in the version used
        // by the test suite does not provide a buildDuration(String) method,
        // so we use the constructor that takes a value and a TimeUnit.
        Duration fiveSeconds = new Duration(5, TimeUnit.SECONDS);

        // Invoke the method under test.
        appender.setReconnectionDelay(fiveSeconds);

        // Verify that the private field 'reconnectionDelay' was updated.
        Field reconDelayField = AbstractSocketAppender.class.getDeclaredField("reconnectionDelay");
        reconDelayField.setAccessible(true);
        Duration storedDelay = (Duration) reconDelayField.get(appender);
        assertEquals("reconnectionDelay field should match the supplied Duration",
                fiveSeconds, storedDelay);

        // Verify that the derived field 'reconnectionDelayMs' reflects the same value in milliseconds.
        Field reconDelayMsField = AbstractSocketAppender.class.getDeclaredField("reconnectionDelayMs");
        reconDelayMsField.setAccessible(true);
        long storedMs = (Long) reconDelayMsField.get(appender);
        assertEquals("reconnectionDelayMs should be 5000 ms for a 5‑second Duration",
                5000L, storedMs);
    }
}
