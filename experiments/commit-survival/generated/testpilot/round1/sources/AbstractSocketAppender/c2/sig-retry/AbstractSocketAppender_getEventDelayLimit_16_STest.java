package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getEventDelayLimit_16_STest {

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
        protected PostProcessor<Object> getPST() {
            // No post‑processor needed for this test
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – we are only interested in the delay‑limit behaviour
        }
    }

    @Test
    public void testGetEventDelayLimit() {
        TestSocketAppender appender = new TestSocketAppender();

        // Verify the default value (should be zero milliseconds)
        Duration defaultDelay = appender.getEventDelayLimit();
        assertNotNull("Default delay must not be null", defaultDelay);
        assertEquals("Default delay should be 0 ms", 0L, defaultDelay.getMilliseconds());

        // Set a custom delay and verify the getter returns the same instance/value
        Duration customDelay = Duration.buildDuration("1234ms"); // 1234 ms
        appender.setEventDelayLimit(customDelay);

        Duration retrievedDelay = appender.getEventDelayLimit();
        assertSame("Getter should return the exact instance set via setter", customDelay, retrievedDelay);
        assertEquals("Custom delay should be 1234 ms", 1234L, retrievedDelay.getMilliseconds());
    }
}
