package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import static org.junit.Assert.*;

public class AbstractSocketAppender_getReconnectionDelay_12_STest {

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
        protected void append(Object eventObject) {
            // No‑op for test
        }

        // The abstract method introduced in newer Logback versions.
        // A simple stub returning null is sufficient for the purpose of this test.
        @Override
        protected PST getPST() {
            return null;
        }
    }

    @Test
    public void testGetReconnectionDelay() {
        TestSocketAppender appender = new TestSocketAppender();

        // Verify the default reconnection delay (Logback's default is 30 seconds)
        Duration defaultDelay = appender.getReconnectionDelay();
        assertNotNull("Default reconnection delay should not be null", defaultDelay);
        Duration expectedDefault = Duration.valueOf("30 seconds");
        assertEquals("Default reconnection delay should be 30 seconds", expectedDefault, defaultDelay);

        // Change the reconnection delay and verify the getter reflects the new value
        Duration customDelay = Duration.valueOf("5 seconds");
        appender.setReconnectionDelay(customDelay);
        assertEquals("Reconnection delay should reflect the value set via setter",
                customDelay, appender.getReconnectionDelay());
    }
}
