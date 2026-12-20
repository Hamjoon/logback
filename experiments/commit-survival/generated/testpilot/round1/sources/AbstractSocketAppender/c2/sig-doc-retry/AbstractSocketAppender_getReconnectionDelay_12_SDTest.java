package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.net.protocol.ProtocolSocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getReconnectionDelay_12_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} so that we can
     * instantiate it and exercise the {@code getReconnectionDelay()} method.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: this test does not need to actually log anything.
        }

        @Override
        protected ProtocolSocketFactory getPST() {
            // For the purpose of this test a {@code null} factory is sufficient.
            return null;
        }

        @Override
        public void start() {
            // Call the superclass implementation to keep the lifecycle consistent.
            super.start();
        }
    }

    @Test
    public void testGetReconnectionDelay() {
        // Create the concrete appender.
        TestSocketAppender appender = new TestSocketAppender();

        // Verify that the default reconnection delay is non‑null.
        Duration defaultDelay = appender.getReconnectionDelay();
        assertNotNull("Default reconnectionDelay should not be null", defaultDelay);

        // Change the reconnection delay via the public setter.
        Duration newDelay = Duration.valueOf("10 seconds");
        appender.setReconnectionDelay(newDelay);

        // The getter should now return the value we set.
        Duration retrieved = appender.getReconnectionDelay();
        assertSame("Getter should return the exact instance set by the setter", newDelay, retrieved);
        assertEquals("Getter should return a Duration equal to the one set", newDelay, retrieved);
    }
}
