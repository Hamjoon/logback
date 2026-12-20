package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getEventDelayLimit_16_STest {

    // Minimal concrete implementation of the abstract class for testing purposes
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: we only need the class to be instantiable
        }

        // AbstractSocketAppender defines an abstract method getPST().
        // For the purpose of this test we can safely return null.
        @Override
        protected PeerSocketAppender getPST() {
            return null;
        }
    }

    @Test
    public void testGetEventDelayLimit() {
        TestSocketAppender appender = new TestSocketAppender();

        // Verify the default value (Logback defines it as Duration.ZERO,
        // but to stay compatible with all versions we compare with a new Duration(0))
        Duration defaultDelay = appender.getEventDelayLimit();
        assertNotNull("Default eventDelayLimit should not be null", defaultDelay);
        assertEquals("Default eventDelayLimit should be zero duration",
                new Duration(0L), defaultDelay);

        // Set a custom Duration and verify the getter returns the same instance
        Duration customDelay = new Duration(5_000L); // 5 seconds
        appender.setEventDelayLimit(customDelay);
        Duration retrievedDelay = appender.getEventDelayLimit();

        assertSame("Getter should return the exact instance set via setter",
                customDelay, retrievedDelay);
    }
}
