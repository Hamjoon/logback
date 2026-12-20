package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getReconnectionDelay_12_STest {

    // Minimal concrete implementation of the abstract class for testing purposes
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we only need the class to be instantiable for the getter test
        }
    }

    @Test
    public void testGetReconnectionDelay() {
        TestSocketAppender appender = new TestSocketAppender();

        // Verify that the default reconnection delay is not null (Logback defines a default)
        Duration defaultDelay = appender.getReconnectionDelay();
        assertNotNull("Default reconnection delay should not be null", defaultDelay);

        // Set a custom reconnection delay and verify the getter returns the same instance
        Duration customDelay = Duration.buildDuration("5 seconds");
        appender.setReconnectionDelay(customDelay);
        Duration retrievedDelay = appender.getReconnectionDelay();

        assertSame("Getter should return the Duration instance that was set", customDelay, retrievedDelay);
    }
}
